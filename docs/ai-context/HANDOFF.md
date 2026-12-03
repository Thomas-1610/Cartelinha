# Handoff

Bastão da última sessão. O histórico permanece em [DEVELOPMENT_LOG.md](DEVELOPMENT_LOG.md). O retrato geral permanece em [DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS.md).

1. Última atualização: 2026-12-03.
2. Objetivo da última sessão: saudação com o nome de quem entrou, sem coração. No lugar dos próximos acontecimentos, uma caixa de proteção com a chance sempre visível e o alerta só quando o horário passa sem registro no prazo.
3. O que foi realizado: `Olá, {nome}` usa `settings.partnerName`, o apelido gravado na conta. Sem nome, fica `Olá`. A caixa chama `CycleCalculator.protectionEstimate`. Dentro do prazo a chance da cartela de 21 fica em cerca de 0,02%. Depois do horário, a caixa fica vermelha pastel e diz quanto tempo resta. Passado o prazo, pede preservativo por 7 dias (2 na minipílula), com início e término. O detalhe abre em "Ver orientação".
4. Arquivos de código alterados: `CycleCalculator.kt`, `CycleCalculatorTest.kt`, `HomeScreen.kt`, `ViewModels.kt`. Memória atualizada nesta sessão.
5. Decisões tomadas: item "Proteção do ciclo é estimativa, não previsão" em [DECISIONS.md](DECISIONS.md).
6. Testes executados: `gradlew.bat :app:testDebugUnitTest --tests com.example.cartelinha.CycleCalculatorTest :app:compileDebugKotlin`, com `JAVA_HOME` em `C:\Program Files\Android\Android Studio\jbr`. BUILD SUCCESSFUL. A tela não foi aberta no aparelho. Não marcar pipeline como verde.
7. Problemas encontrados: nenhum defeito de compilação. A chance não é um exame da pessoa; é a taxa publicada repartida nos dias do ciclo.
8. Problemas ainda não resolvidos: os de [PENDING_TASKS.md](PENDING_TASKS.md).
9. Atividades interrompidas: nenhuma. Falta ver a caixa no celular, com o horário já passado e sem registrar a tomada.
10. Próxima atividade recomendada: atender o pedido da pessoa. Não commitar sem autorização. Não transformar o percentual numa fórmula nova sem decisão.
11. Comandos para continuar: `git status` e `git branch --show-current` antes de editar. Testes: `$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"; .\gradlew.bat :app:testDebugUnitTest --tests com.example.cartelinha.CycleCalculatorTest`.
12. Cuidados: não ampliar o `packageScope` do R8; não mudar entidades Room sem migration; não tratar as regras do Firestore como revisão já feita; não voltar a agendar o lembrete para todo dia civil; não avisar o homem no minuto exato do horário; não apresentar a chance como previsão médica; não descartar alterações alheias no Git; não fazer commit, push ou troca de branch sem pedido.

## Onde o Git estava

Branch `fix/crash-na-abertura-do-release`. HEAD `b59de34`. Working tree com a memória, os lembretes e esta tela. Não foi verificado se a branch já entrou em `develop` ou `main`.

## Frase-chave de continuidade

`revezamento-cartelinha-protecao-ciclo-20261203`

Uma conversa nova que leu este arquivo deve ser capaz de repetir essa frase. Ela não descreve uma feature. Só prova que o bastão foi lido.

## Validação desta sessão

- `CycleCalculatorTest` passou, inclusive graça de 12 horas, falha no 4º dia, tomada atrasada, minipílula e placebo.
- `compileDebugKotlin` passou.
- A tela não foi aberta num aparelho.
- Nada foi commitado.
