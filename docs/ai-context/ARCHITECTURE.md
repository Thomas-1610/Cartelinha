# Arquitetura

Mapa técnico para não reimplementar o que já existe. Detalhe de Firebase operacional continua em [FIREBASE_SETUP.md](../../FIREBASE_SETUP.md). Publicação continua em [publicação e rollback](../publicacao-e-rollback.md). Segredos continuam em [ambientes e segredos](../ambientes-e-segredos.md).

## Visão geral

App Android de um módulo (`:app`). UI em Jetpack Compose. Estado de negócio no Room e no DataStore. Cálculo puro em `domain`. Sincronização opcional com Firebase. Lembretes agendados no aparelho. Não há servidor próprio nem API HTTP do projeto.

Injeção manual em [AppContainer](../../app/src/main/java/com/example/cartelinha/core/AppContainer.kt). Não há Hilt, Koin nem outro framework de DI no Gradle.

## Diretórios

| Caminho | Responsabilidade |
| --- | --- |
| `app/src/main/java/com/example/cartelinha/` | `CartelinhaApp`, `MainActivity` |
| `ui/navigation` | Rotas e `AppNavHost` |
| `ui/onboarding` | Boas-vindas, login, escolha de perfil e de método |
| `ui/setup` | Assistente de configuração do esquema |
| `ui/home` | Início de quem usa o método e início de quem acompanha |
| `ui/calendar` | Calendário e detalhe do ciclo |
| `ui/history` | Histórico |
| `ui/settings` | Ajustes, conta, permissões, vínculo |
| `ui/viewmodel` | `ViewModels`, `AccountViewModel`, `PartnerViewModel` |
| `ui/components`, `ui/theme` | Componentes e tema Material 3 |
| `domain` | `CycleCalculator`, `DayInfo`, `Milestone`, `CycleProgress` |
| `data/model` | Enums, `ContraceptiveConfig`, `MethodCatalog` |
| `data/local` | Room, DAOs, entidades, `OfflineSnapshotStore` |
| `data/prefs` | DataStore `settings` |
| `data/repo` | `CycleRepository` |
| `data/remote` | `AuthRepository`, `SyncRepository`, `SyncManager`, `RemoteModels` |
| `notifications` | Alarmes, receivers, worker, FCM |
| `firebase/` | `firestore.rules`, `schema-findings.txt` |
| `.github/workflows` | CI, CD, release, rollback, CodeQL |

## Comunicação

`CartelinhaApp` cria o `AppContainer`. As telas recebem o container. O `SyncManager` observa o Room da dona e envia config e registros ao Firestore. No aparelho de quem acompanha, observa o Firestore e grava no Room, para a UI existente funcionar sem uma segunda implementação. Comentário em [SyncManager.kt](../../app/src/main/java/com/example/cartelinha/data/remote/SyncManager.kt).

`OfflineSnapshotStore` grava `filesDir/couple_snapshot.json` com a última cartela conhecida, no máximo 120 dias de registros. Comentário na classe.

## Banco local

[CartelinhaDatabase](../../app/src/main/java/com/example/cartelinha/data/local/CartelinhaDatabase.kt): nome `cartelinha.db`, versão 1, `exportSchema = false`, sem `fallbackToDestructiveMigration` e sem classe de migration.

Entidades em [Entities.kt](../../app/src/main/java/com/example/cartelinha/data/local/Entities.kt):

- `contraceptive_config`: uma linha (`id = 1`) com método, esquema, tamanhos, âncora (`cycleAnchorEpochDay`), horário do lembrete e flags.
- `daily_records`: uma linha por `epochDay`, status, `takenAtMillis`, nota, `editCount`.
- `record_edits`: log de correções manuais.

Conversores Room para `SchemeType` e `RecordStatus` pelo nome do enum.

DataStore `settings` ([SettingsRepository](../../app/src/main/java/com/example/cartelinha/data/prefs/SettingsRepository.kt)): onboarding, setup, papel, nomes, lembretes, soneca, vínculo, `authUid`, `coupleId`, reset de registros.

## Modelo de domínio

`SchemeType`: `PACK`, `CONTINUOUS`, `PERIODIC`.

`SlotType`: `ACTIVE_PILL`, `PLACEBO_PILL`, `PAUSE`, `INTERVAL`, `NONE`.

`RecordStatus`: `TAKEN`, `MISSED`, `SKIPPED_PLACEBO`.

`cycleLength`: cartela = `packSize + pauseDays`; contínuo = `packSize`; periódico = doses vezes intervalo mais pausa. Ver `ContraceptiveConfig.cycleLength`.

Presets em `MethodCatalog`: cartelas 21+7, 24+4, 28 (21+7, 24+4, 26+2), minipílula, uso contínuo, injetável mensal (30 dias) e trimestral (91), adesivo, anel e método manual.

`CycleCalculator.dayInfo` devolve dia fora do ciclo quando a data é anterior à âncora.

## Firebase

Auth: e-mail e senha em `AuthRepository` (`signIn`, `signUp`, `signOut`, reautenticação, `delete`).

Firestore, conforme comentário de [SyncRepository](../../app/src/main/java/com/example/cartelinha/data/remote/SyncRepository.kt) e [schema-findings.txt](../../firebase/schema-findings.txt):

- `users/{uid}`
- `couples/{coupleId}` com `coupleId` igual ao uid da dona
- `couples/{coupleId}/cycle/config` — escrita da dona
- `couples/{coupleId}/records/{epochDay}`
- `couples/{coupleId}/edits/{epochDay_millis}`
- `inviteCodes/{code}` — 6 caracteres, uso único, expira em 72 horas
- `fcmTokens/{uid}`

Regras em [firebase/firestore.rules](../../firebase/firestore.rules). O arquivo diz que são regras de protótipo e que devem ser revisadas antes de compartilhar o app amplamente. Autorização: usuário autenticado; membro do casal para leitura; dona para a cartela; parceiro entra com código válido e pode sair removendo o próprio uid.

Não há backend além do Firebase do projeto. `google-services.json` está em `app/`. Keystores, `local.properties` e contas de serviço estão fora do Git pelo [.gitignore](../../.gitignore).

## Navegação

Rotas em `Routes` ([CartelinhaNavHost.kt](../../app/src/main/java/com/example/cartelinha/ui/navigation/CartelinhaNavHost.kt)): `splash`, `welcome`, `login`, `profile`, `method`, `setup/{methodId}`, `home`, `calendar`, `cycle`, `history`, `settings`, `account`, `permissions`, `partner`.

Abas: início, calendário, histórico, ajustes. Depois do perfil, quem já configurou vai para `home`; quem ainda não configurou vai para `method`; quem acompanha e já está vinculado vai para `home`; caso contrário, para `partner`.

## Lembretes

[ReminderScheduler](../../app/src/main/java/com/example/cartelinha/notifications/ReminderScheduler.kt): um alarme exato no próximo dia que pede aviso. Antes da data de início e em dia de intervalo não toca. No dia de tomada ou placebo lembra de registrar e, no celular da mulher, repete a cada 5 minutos até o registro. Na pausa, no mesmo horário, avisa quantos dias faltam para a próxima cartela (ou para retomar o uso, no esquema periódico). No celular do homem, o aviso de que ela não tomou espera 5 minutos; quando o registro sincroniza, ele recebe que o remédio foi tomado. Também agenda marcos do ciclo. Worker de segurança reagenda, e a abertura do app também. `ReminderReceiver`, `ReminderActionReceiver`, `BootReceiver`, `RescheduleWorker`, `NotificationHelper`, `CartelinhaMessagingService`. A escolha do dia está em `CycleCalculator.nextReminderOccasion` e o instante do alarme em `nextReminderTrigger`.

## Build

Um `application`. Sem product flavors. `release` assina só se `KEYSTORE_FILE` ou `RELEASE_STORE_FILE` existir. Otimização R8 ligada no release com `packageScope` só `androidx.**`. O comentário no Gradle explica que incluir `kotlin.**` ou `kotlinx.**` quebrou a abertura do app. Versão lida de `version.properties`, com sufixo opcional `VERSION_NAME_SUFFIX`.

## Pipelines

Definidas no repositório. O resultado da última execução no GitHub não foi consultado ao escrever este mapa.

- [ci.yml](../../.github/workflows/ci.yml): push em qualquer branch e pull request para `develop` ou `main`. Jobs: qualidade (integridade, Lint, `testDebugUnitTest`, dependências, `assembleDebug`), segurança (wrapper e busca de segredos), grafo de dependências, política da pull request, integração no emulador API 30 com `connectedDebugAndroidTest` em PR e em push de `develop`/`main`.
- [cd-homologacao.yml](../../.github/workflows/cd-homologacao.yml): depois da CI bem-sucedida em `develop`, environment `homologation`.
- [cd-producao.yml](../../.github/workflows/cd-producao.yml): depois da CI bem-sucedida em push na `main`, environment `production`.
- [preparar-release.yml](../../.github/workflows/preparar-release.yml) e [rollback.yml](../../.github/workflows/rollback.yml): `workflow_dispatch`.
- [codeql.yml](../../.github/workflows/codeql.yml).

## Testes existentes

- [CycleCalculatorTest](../../app/src/test/java/com/example/cartelinha/CycleCalculatorTest.kt): cartela 21+7, 28 com placebo, 24+4, injetável de 91 dias, adesivo, anel, marco periódico, dias de calendário, dia anterior à âncora, lembrete que espera a data de início, contagem da pausa, salto do intervalo e placebo ainda como tomada.
- [ExampleUnitTest](../../app/src/test/java/com/example/cartelinha/ExampleUnitTest.kt): afirma que 2 + 2 = 4. É o teste de exemplo do Android.
- [ExampleInstrumentedTest](../../app/src/androidTest/java/com/example/cartelinha/ExampleInstrumentedTest.kt): afirma que o package é `com.example.cartelinha`.

Não há testes de Room, DataStore, Firebase, navegação ou notificações no código.
