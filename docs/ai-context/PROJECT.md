# Cartelinha

Aplicativo Android para lembrar e acompanhar a rotina de um método anticoncepcional. Organiza o dia, o lembrete e o histórico no próprio celular. Conta e compartilhamento com outra pessoa são opcionais. Não substitui orientação de um profissional de saúde. A descrição para quem instala o app está no [README](../../README.md).

## Problema

Quem usa cartela, uso contínuo ou intervalo de dias precisa saber o que corresponde a hoje, se a dose foi tomada e quando vem o próximo marco. Sem um registro local, isso fica na memória ou em anotações soltas. Se duas pessoas acompanham a mesma rotina, o celular de uma não enxerga o da outra.

## Público

Quem usa o método no dia a dia e, se quiser, outra pessoa que acompanha pelo vínculo de um código. O perfil no app é `UserRole.WOMAN` ou `UserRole.MAN` em [Models.kt](../../app/src/main/java/com/example/cartelinha/data/model/Models.kt). O comentário do enum diz que isso não é uma limitação de gênero.

## Funcionalidades principais

Confirmadas pela existência de telas, repositórios ou serviços, e também listadas no README:

- Escolha de método e esquema: cartela, uso contínuo ou intervalo. Catálogo em `MethodCatalog`.
- Dia de hoje, calendário, histórico e registro de tomada ou falta.
- Lembrete no horário escolhido, no próprio aparelho. Só toca em dia de tomada, placebo ou pausa. Antes da data de início e no intervalo entre doses, não. Na pausa, o texto diz quantos dias faltam para a próxima cartela. Se a tomada não for registrada, o lembrete dela repete a cada 5 minutos. O homem só ouve que ela não tomou 5 minutos depois do horário, e recebe outro aviso quando ela registra.
- Uso sem conta. Os registros ficam no Room e há um snapshot local para abrir sem internet.
- Conta por e-mail e senha para recuperar dados em outro aparelho.
- Código de convite para outra pessoa acompanhar a rotina.

## Tecnologias

Versões em [gradle/libs.versions.toml](../../gradle/libs.versions.toml) e SDK em [app/build.gradle.kts](../../app/build.gradle.kts):

- Kotlin 2.2.10, Android Gradle Plugin 9.5.1, KSP 2.2.10-2.0.2
- Jetpack Compose (BOM 2026.02.01) e Material 3
- Navigation Compose 2.10.1, Lifecycle 2.6.1, Activity Compose 1.8.0
- Room 2.8.4, DataStore Preferences 1.2.1, WorkManager 2.12.0
- Firebase BOM 34.4.0: Authentication, Firestore e Cloud Messaging
- Java 11 na compilação do app; Java 25 nos workflows
- `minSdk` 29, `targetSdk` e `compileSdk` 37
- `applicationId` `com.example.cartelinha`
- Versão publicada no repositório: `VERSION_NAME=1.0.1`, `VERSION_CODE=2` em [version.properties](../../version.properties)

## Objetivos de longo prazo

Não há um roadmap escrito no repositório além do que já foi publicado. O [CHANGELOG](../../CHANGELOG.md) registra a 1.0.0 (2026-11-26) como primeira versão e a 1.0.1 (2026-11-27) como correção do APK de release que não abria. Não inventar marcos futuros aqui.

## Características importantes

- O cálculo do ciclo não depende da interface. Está em `CycleCalculator`.
- O app funciona sem internet. Firebase só entra com conta e sincronização.
- `main` é o que está publicado. `develop` junta o que já foi aceito. O caminho está em [fluxo de desenvolvimento](../fluxo-de-desenvolvimento.md).
- O pacote ainda é `com.example.cartelinha`. Isso está no `applicationId` e no teste instrumentado.
