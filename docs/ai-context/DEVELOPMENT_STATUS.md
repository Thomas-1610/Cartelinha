# Estado do desenvolvimento

Retrato de 2026-12-02, conferido no código e nos arquivos de configuração. Não descreve o resultado de uma execução de pipeline nesta data.

Versão no repositório: **1.0.1** (`VERSION_CODE` 2). Checkout observado: branch `fix/crash-na-abertura-do-release`, alinhada com `origin/fix/crash-na-abertura-do-release`. Working tree estava limpo antes desta memória. O commit da ponta é `b59de34` (`fix: corrige o APK de release que fechava ao abrir`). Não foi verificado aqui se essa branch já está contida em `develop` ou `main`.

## Concluídas

Há implementação correspondente. Isso não significa cobertura de teste nem publicação conferida no GitHub nesta sessão.

- Acompanhamento do dia, calendário, histórico e registro diário: telas em `ui/home`, `ui/calendar`, `ui/history` e `CycleRepository`.
- Esquemas de cartela, contínuo e periódico, com o catálogo de métodos.
- Cálculo puro do ciclo, com testes unitários em `CycleCalculatorTest`.
- Lembretes locais: agendador, receivers, boot e worker. O horário configurado só dispara em dia de tomada, placebo ou pausa. Na pausa, a notificação informa os dias até a próxima cartela. A tomada da mulher repete a cada 5 minutos até o registro. O homem é avisado da falta só depois de 5 minutos e da tomada quando o registro chega.
- Persistência local: Room versão 1 e DataStore.
- Snapshot offline em `couple_snapshot.json`.
- Conta Firebase por e-mail e senha, incluindo sair e apagar a conta na tela de conta.
- Casal por código de convite e papéis dona/parceiro no `SyncManager`.
- CI, CD de homologação, CD de produção, preparar release, rollback e CodeQL existem como workflows.
- 1.0.0 e 1.0.1 estão no CHANGELOG. O README aponta o download para a release `v1.0.1`.

## Em desenvolvimento

Nenhuma alteração de produto estava pela metade no working tree em 2026-12-02. Não há `TODO` ou `FIXME` no código Kotlin, Gradle ou Markdown pesquisado nessa data.

A memória persistente para agentes (esta pasta, `AGENTS.md` e `.cursor/rules`) foi adicionada em 2026-12-02 e ainda não foi commitada. No mesmo dia, o lembrete passou a respeitar o ciclo e a repetir a tomada a cada 5 minutos, com o aviso correspondente no celular do homem. Essas alterações de código também estão só no working tree.

## Não iniciadas

Não há lista de produto pendente escrita pelo projeto. Itens abaixo são lacunas visíveis no código, não um roadmap aprovado. Detalhe e critério de pronto estão em [PENDING_TASKS.md](PENDING_TASKS.md).

- Troca do `applicationId` `com.example.cartelinha`, se um dia for desejada. Não há issue no repositório exigindo isso.
- Exportação de schema Room e migrations. O banco está na versão 1 sem schema exportado.
- Testes além do cálculo do ciclo e dos dois testes de exemplo.
- Revisão das regras do Firestore além do comentário que as chama de protótipo.

## Bugs conhecidos

Nenhum bug aberto foi encontrado em comentário `TODO`/`FIXME` ou em issue local. O bug do APK de release que fechava ao abrir está registrado como corrigido no CHANGELOG 1.0.1 e no commit `b59de34`. Esta sessão não reinstalou o APK para confirmar.

## Problemas técnicos

- `applicationId` e namespace continuam `com.example.cartelinha`.
- Room `exportSchema = false`, versão 1, sem migration. Uma mudança de entidade quebra atualização de quem já tem o banco, a menos que uma migration seja adicionada antes.
- [firestore.rules](../../firebase/firestore.rules) diz: "Prototype rules: review before sharing the app widely."
- A otimização de release está restrita a `androidx.**` por causa do crash da 1.0.1. Ampliar o escopo do R8 sem um APK de release testado repete esse problema.
- `ExampleUnitTest` não protege comportamento do app.

## Testes

Unitários de domínio existem e são específicos, inclusive a escolha do dia do lembrete em `CycleCalculatorTest`. O teste unitário de exemplo e o instrumentado de package name continuam no projeto. O job `integracao` roda `connectedDebugAndroidTest` no emulador API 30, mas o único teste instrumentado encontrado é o de package. Em 2026-12-02 rodou `gradlew.bat :app:testDebugUnitTest --tests com.example.cartelinha.CycleCalculatorTest` com o JBR do Android Studio (`JAVA_HOME` não estava definido no shell), de novo depois da repetição de 5 minutos. Resultado: BUILD SUCCESSFUL. Lint e `assembleDebug` não rodaram. O alarme e a notificação do parceiro não foram vistos num aparelho.

## Build

`assembleDebug` faz parte do job `qualidade`. Não foi executado ao montar este retrato. Release assinado depende de keystore fora do Git.

## Pipelines

Workflows presentes e descritos em [ARCHITECTURE.md](ARCHITECTURE.md). Última execução no GitHub: não verificada nesta sessão.

## Deploy

O fluxo documentado publica APK na GitHub Release a partir de `main`, com aprovação no environment `production`. O README declara a versão pública 1.0.1. Não foi aberta a página de Releases nesta sessão para confirmar o asset.

## Próximos marcos

Nenhum marco de produto está escrito no repositório depois da 1.0.1. Não criar um marco aqui sem pedido.
