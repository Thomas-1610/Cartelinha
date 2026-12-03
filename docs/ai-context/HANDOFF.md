# Handoff

Bastão da última sessão. O histórico permanece em [DEVELOPMENT_LOG.md](DEVELOPMENT_LOG.md). O retrato geral permanece em [DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS.md).

1. Última atualização: 2026-12-03, depois da tabela de faltas.
2. Objetivo da última sessão: a chance acompanha cada dia marcado como esquecido no calendário, o número segue a cor do app e o detalhe abre numa tabela.
3. O que foi realizado: a seção se chama "Chance média". O percentual usa `titleMedium`, o mesmo tamanho do título da cartela. Com falta, a caixa diz para usar outro meio, lista os dias não tomados em vermelho e, embaixo, "Preservativo: usar até {data}". O modal ocupa a largura da tela e a tabela usa texto `bodyLarge`. A conta continua sendo a referência sem falha mais uma janela por falta, inclusive dia futuro.
4. Arquivos de código alterados: `CycleCalculator.kt`, `CycleCalculatorTest.kt`, `HomeScreen.kt`, `ViewModels.kt`. Memória atualizada nesta sessão.
5. Decisões tomadas: itens "Cada falta do calendário soma uma janela" e "Proteção do ciclo é estimativa, não previsão" em [DECISIONS.md](DECISIONS.md).
6. Testes executados: `gradlew.bat :app:testDebugUnitTest --tests com.example.cartelinha.CycleCalculatorTest :app:compileDebugKotlin`, com `JAVA_HOME` em `C:\Program Files\Android\Android Studio\jbr`. BUILD SUCCESSFUL. A tela não foi aberta no aparelho. Não marcar pipeline como verde.
7. Problemas encontrados: nenhum defeito de compilação. A bula do Ciclo 21 não publica percentual por comprimido. O número somado é estimativa para organizar a rotina. A bula injetável não foi conferida nesta sessão.
8. Problemas ainda não resolvidos: os de [PENDING_TASKS.md](PENDING_TASKS.md).
9. Atividades interrompidas: nenhuma. Falta abrir a tabela no celular com vários dias marcados como esquecidos, inclusive depois de hoje.
10. Próxima atividade recomendada: atender o pedido da pessoa. Não commitar sem autorização. Não voltar a contar só até hoje, nem a usar um único percentual para qualquer quantidade de faltas.
11. Comandos para continuar: `git status` e `git branch --show-current` antes de editar. Testes: `$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"; .\gradlew.bat :app:testDebugUnitTest --tests com.example.cartelinha.CycleCalculatorTest`.
12. Cuidados: não ampliar o `packageScope` do R8; não mudar entidades Room sem migration; não tratar as regras do Firestore como revisão já feita; não voltar a agendar o lembrete para todo dia civil; não avisar o homem no minuto exato do horário; não apresentar a chance como previsão médica; não descartar alterações alheias no Git; não fazer commit, push ou troca de branch sem pedido.

## Onde o Git estava

Branch `fix/crash-na-abertura-do-release`. HEAD `b59de34`. Working tree com a memória, os lembretes e esta tela. Não foi verificado se a branch já entrou em `develop` ou `main`.

## Frase-chave de continuidade

`revezamento-cartelinha-tabela-falta-20261203`

Uma conversa nova que leu este arquivo deve ser capaz de repetir essa frase. Ela não descreve uma feature. Só prova que o bastão foi lido.

## Validação desta sessão

- `CycleCalculatorTest` passou, inclusive quatro faltas no calendário (uma delas depois do instante do teste), graça de 12 horas, minipílula e placebo.
- `compileDebugKotlin` passou.
- A tela não foi aberta num aparelho.
- Nada foi commitado.
