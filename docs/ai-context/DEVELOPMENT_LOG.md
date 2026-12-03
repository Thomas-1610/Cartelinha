# Histórico de desenvolvimento

Registros novos entram no topo. Não apague entradas antigas. O histórico de versões do aplicativo continua no [CHANGELOG](../../CHANGELOG.md). Este arquivo é o histórico das sessões de desenvolvimento, não o changelog público.

## 2026-12-03 — Texto da chance média

- Objetivo: modal mais largo, percentual no tamanho do título e texto direto na caixa.
- Alterações: `HomeScreen.kt`. Seção "Chance média". Dias não tomados em vermelho. "Preservativo: usar até {data}".
- Testes: `compileDebugKotlin` com o JBR do Android Studio. Tela não aberta no aparelho.
- Resultado: no working tree, sem commit.

## 2026-12-03 — Proteção acompanha cada falta do calendário

- Objetivo: o número deixa de ser preto e solto; o modal vira tabela; cada dia marcado como esquecido, mesmo futuro, entra na conta.
- Fonte: bula do Ciclo 21 (12 horas e 7 dias de preservativo, sem percentual por comprimido) e bula da Norestin (3 horas e 48 horas, 0,5% e cerca de 5% ao ano).
- Alterações: `CycleCalculator.protectionEstimate`, `HomeScreen.kt`, teste de quatro faltas.
- Testes: `CycleCalculatorTest` e `compileDebugKotlin` com o JBR do Android Studio. BUILD SUCCESSFUL. Tela não aberta no aparelho.
- Resultado: no working tree, sem commit.

## 2026-12-03 — Nome na saudação e proteção do ciclo

- Objetivo: tirar o coração da saudação e usar o nome da conta. Trocar os próximos acontecimentos por uma caixa de chance e orientação quando a dose sai do prazo.
- Alterações: `CycleCalculator.protectionEstimate`, `HomeScreen.kt`, `ViewModels.kt`, testes em `CycleCalculatorTest`.
- Testes executados: `gradlew.bat :app:testDebugUnitTest --tests com.example.cartelinha.CycleCalculatorTest :app:compileDebugKotlin` com o JBR do Android Studio. BUILD SUCCESSFUL. A tela não foi aberta no aparelho.
- Resultado: no working tree, sem commit. Branch `fix/crash-na-abertura-do-release`.

## 2026-12-03 — Tela inicial da mulher em uma caixa

- Objetivo: juntar horário, nome, data e botões de registro na caixa rosa, e trocar "Restantes" por "Término" no progresso.
- Alterações: `HomeScreen.kt`. O nome é `displayName` salvo na configuração. A data usa o dia de hoje. A caixa branca do dia saiu. O celular do homem não mudou.
- Testes executados: `gradlew.bat :app:compileDebugKotlin` com o JBR do Android Studio. BUILD SUCCESSFUL. Sem teste de tela e sem aparelho.
- Resultado: no working tree, sem commit. Branch `fix/crash-na-abertura-do-release`.

## 2026-12-02 — Repetição da tomada e aviso do homem

- Objetivo: reenviar o lembrete da mulher a cada 5 minutos até ela registrar a tomada. Avisar o homem só depois de 5 minutos se ela não tomou. Quando ela registra, avisar o homem que o remédio foi tomado.
- Alterações: alarme de repetição separado do alarme do dia. O instante do homem, na tomada, soma 5 minutos em `CycleCalculator.nextReminderTrigger`. O sincronismo dele publica a notificação de tomada quando o registro de hoje passa a ser TAKEN. Registrar pela tela ou pela notificação cancela a repetição.
- Arquivos: `CycleCalculator.kt`, `CycleCalculatorTest.kt`, `ReminderScheduler.kt`, `ReminderReceiver.kt`, `ReminderActionReceiver.kt`, `NotificationHelper.kt`, `ViewModels.kt`, `SyncManager.kt`, `CartelinhaApp.kt`.
- Testes executados: `gradlew.bat :app:testDebugUnitTest --tests com.example.cartelinha.CycleCalculatorTest` com o JBR do Android Studio. BUILD SUCCESSFUL. Não rodou lint, `assembleDebug` nem os dois celulares.
- Resultado: no working tree, sem commit. Branch `fix/crash-na-abertura-do-release`.

## 2026-12-02 — Lembrete segue o dia do ciclo

- Objetivo: não lembrar todo dia no horário marcado. Esperar a data de início. Na pausa, avisar quantos dias faltam para a próxima cartela.
- Alterações: `CycleCalculator.nextReminderOccasion` escolhe o próximo dia. O agendador usa essa data. O receiver publica a tomada, o placebo ou o texto da pausa. Dias de intervalo e dias anteriores à âncora não geram alarme.
- Arquivos de código: `CycleCalculator.kt`, `ReminderScheduler.kt`, `ReminderReceiver.kt`, `NotificationHelper.kt`, `CycleCalculatorTest.kt`.
- Memória: `PROJECT.md`, `ARCHITECTURE.md`, `DEVELOPMENT_STATUS.md`, `DECISIONS.md`, `HANDOFF.md` e este log.
- Testes executados: `gradlew.bat :app:testDebugUnitTest --tests com.example.cartelinha.CycleCalculatorTest` com `JAVA_HOME` no JBR do Android Studio. BUILD SUCCESSFUL. Não rodou lint, `assembleDebug` nem o app no aparelho.
- Resultado: comportamento novo no working tree, sem commit. Branch continua `fix/crash-na-abertura-do-release`.

## 2026-12-02 — Memória persistente para agentes

- Objetivo: criar o sistema de continuidade entre agentes, sem alterar o aplicativo.
- Alterações: documentação de contexto, `AGENTS.md`, regras do Cursor e um parágrafo no README.
- Arquivos criados: `docs/ai-context/PROJECT.md`, `ARCHITECTURE.md`, `DEVELOPMENT_STATUS.md`, `DEVELOPMENT_LOG.md`, `DECISIONS.md`, `PENDING_TASKS.md`, `HANDOFF.md`, `AGENTS.md`, `.cursor/rules/project-context.mdc`, `development-rules.mdc`, `git-workflow.mdc`.
- Arquivo modificado: `README.md`, somente o parágrafo que aponta para `AGENTS.md` e `docs/ai-context/HANDOFF.md`.
- Problemas: nenhum no código do app. O working tree estava limpo antes desta sessão.
- Testes executados: nenhum teste Gradle. Verificações feitas: os 7 arquivos de `docs/ai-context/`, `AGENTS.md` e as 3 regras existem; as 3 regras têm `alwaysApply: true`; `git check-ignore` não ignorou esses caminhos; o diff rastreado é só o parágrafo do README. Os demais arquivos estão untracked.
- Resultado: memória inicial preenchida a partir do código e dos documentos já existentes. Nada commitado. A injeção das regras numa conversa nova não foi testada.
- Observação: checkout em `fix/crash-na-abertura-do-release`. A branch não foi trocada.

## Antes desta pasta existir

O que o repositório já registrava, sem transformar commit em sessão detalhada:

- 2026-11-26: versão 1.0.0 no CHANGELOG. Primeira versão publicada do acompanhamento, lembrete, calendário, histórico, conta, uso offline e vínculo por código.
- 2026-11-27: versão 1.0.1 no CHANGELOG. Correção do APK de release que não abria. Commit local visível na ponta da branch atual: `b59de34`.
- Fluxo Git, CI e CD já documentados em `docs/` e `.github/workflows/` antes desta sessão.
