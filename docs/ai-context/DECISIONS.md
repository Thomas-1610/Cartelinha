# Decisões técnicas

Cada item abaixo está ancorado num arquivo do repositório. Não é uma proposta. Se uma decisão for substituída, acrescente um item novo com a data e o motivo. Não reescreva o item antigo para fazê-lo dizer outra coisa.

## Cálculo do ciclo fora da interface

- Decisão: `CycleCalculator` é um objeto de funções puras, sem Android e sem banco.
- Problema: o dia da cartela, a pausa e o intervalo não podem mudar conforme a tela.
- Alternativas: não há registro escrito de outras opções consideradas.
- Motivo registrado: o comentário da classe e a seção "Como o aplicativo é organizado" do README.
- Consequência: tela nova deve chamar o calculador. Não duplicar a conta do ciclo na UI.

## Local primeiro, Firebase opcional

- Decisão: registros no Room. Conta e sincronização só quando a pessoa entra.
- Problema: o acompanhamento precisa funcionar sem internet.
- Alternativas: não documentadas como opções rejeitadas.
- Motivo: README e existência de `CycleRepository` independente de `SyncManager`.
- Consequência: feature de rotina não pode exigir rede. Sync é camada extra.

## Injeção manual

- Decisão: `AppContainer` cria repositórios e serviços.
- Problema: concentrar a criação sem um framework.
- Alternativas: Hilt ou Koin não aparecem nas dependências.
- Motivo: comentário em `AppContainer.kt`: "Injeção de dependência manual e simples."
- Consequência: serviço novo entra no container. Não adicionar framework de DI sem uma decisão nova.

## Casal identificado pelo uid da dona

- Decisão: `coupleId` é o uid de quem cria o casal. O parceiro entra por código e passa a constar em `memberIds`.
- Problema: dois aparelhos precisam do mesmo documento sem um backend próprio.
- Alternativas: não registradas.
- Motivo: comentário e `createCouple` em `SyncRepository.kt`. Escrita da config e dos registros é da dona, segundo `schema-findings.txt` e as regras.
- Consequência: não gerar outro id de casal nem deixar o parceiro sobrescrever a cartela sem uma decisão e uma mudança de regras.

## Convite de 6 caracteres, 72 horas, uso único

- Decisão: código em `inviteCodes/{code}`, gerado com alfabeto sem caracteres ambíguos, expira em 72 horas.
- Problema: vincular o segundo aparelho sem compartilhar senha.
- Alternativas: não registradas.
- Motivo: comentários e `TimeUnit.HOURS.toMillis(72)` em `SyncRepository.kt`.
- Consequência: mudar prazo ou formato exige código, regras do Firestore e este registro.

## R8 do release só em `androidx.**`

- Decisão: otimização do release ligada, com escopo de pacote limitado a `androidx.**`.
- Problema: incluir `kotlin.**` ou `kotlinx.**` tornava classes internas inacessíveis e o app fechava ao abrir. CHANGELOG 1.0.1.
- Alternativas: otimização desligada, ou escopo amplo. A ampla quebrou o release.
- Motivo: comentário em `app/build.gradle.kts`.
- Consequência: não ampliar `packageScope` sem gerar e abrir um APK de release.

## Branches `main` e `develop`

- Decisão: `main` é o publicado. `develop` é a integração. Trabalho entra por pull request. Sem commit direto nessas duas.
- Problema: separar o que já foi para o público do que ainda espera a próxima versão.
- Alternativas: não registradas neste arquivo.
- Motivo: [fluxo de desenvolvimento](../fluxo-de-desenvolvimento.md).
- Consequência: agente não commita em `main` ou `develop` e não troca de branch sem autorização.

## Cada falta do calendário soma uma janela

- Decisão: toda dose marcada como não tomada no ciclo entra na referência, inclusive dia futuro. A chance é a referência sem falha mais uma janela por falta. O preservativo continua sendo 7 dias a partir da falta mais recente na cartela combinada, e 48 horas na minipílula.
- Problema: a conta anterior usava um único valor enquanto houvesse qualquer falta, e só olhava até hoje. Quatro dias marcados no calendário apareciam como uma falta.
- Fonte conferida em 2026-12-03: bula do Ciclo 21 (levonorgestrel + etinilestradiol) — atraso menor que 12 horas não pede preservativo; atraso maior que 12 horas, ou mais de um comprimido, pede preservativo por 7 dias. A bula não publica percentual por comprimido. Bula da Norestin (noretisterona 0,35 mg) — mais de 3 horas pede preservativo por 48 horas, e cita cerca de 0,5% ao ano no uso rigoroso e cerca de 5% com atraso ou omissão.
- Consequência: não voltar a ignorar falta marcada depois de hoje. Não apresentar o percentual somado como se estivesse escrito na bula.

## Proteção do ciclo é estimativa, não previsão

- Decisão: a caixa única da tela inicial da mulher mostra uma chance de referência e, só quando a dose passa do horário sem registro no prazo, o alerta e a orientação de preservativo. A conta está em `CycleCalculator.protectionEstimate`.
- Prazos: pílula combinada e uso contínuo, 12 horas; minipílula, 3 horas; adesivo, 24 horas; anel, 48 horas; injetável, 24 horas. Preservativo por 7 dias, ou 2 dias na minipílula, contados do dia da falha.
- Números: sem falha, a taxa anual de uso perfeito (0,3 por 100, ou 0,2 no injetável) repartida pelos dias de dose do ciclo. Com falha aberta, a taxa de uso típico (7 por 100, ou 4 no injetável) repartida pelos dias de preservativo. Numa cartela de 21 doses isso aparece como cerca de 0,02% e, na falha, cerca de 0,13%.
- Problema: um percentual inventado para cada hora atrasada pareceria precisão médica e estaria errado.
- Alternativas: esconder o número. O pedido pede a chance sempre visível.
- Motivo: pedido de 2026-12-03, com os prazos públicos de bula e de orientação de contracepção hormonal.
- Consequência: não trocar esses percentuais por uma fórmula que some risco a cada hora. A frase da tela deixa claro que não é previsão médica. Dias anteriores à criação da configuração não entram como falta.

## Repetição da tomada a cada 5 minutos

- Decisão: no celular da mulher, depois do horário, o lembrete de tomada volta a cada 5 minutos até ela registrar que tomou. No celular do homem, o aviso de que ela não tomou só sai 5 minutos depois do horário configurado por ela. Quando o registro de tomada chega, ele recebe "Remédio tomado no horário". A pausa não entra nessa repetição.
- Problema: o lembrete tocava uma vez, e o homem era avisado no mesmo instante, antes de ela ter tempo de registrar.
- Alternativas: usar a soneca já existente, que depende de um toque e tem outro prazo. A repetição pedida é automática e fixa em 5 minutos.
- Motivo: pedido de 2026-12-02. O atraso do homem está em `CycleCalculator.nextReminderTrigger`. A repetição usa um alarme separado, para não apagar o alarme do dia seguinte.
- Consequência: não voltar a avisar o homem no minuto do horário. Não alongar a repetição para o dia seguinte: à meia-noite ela para, e o novo dia tem o próprio horário. A soneca manual continua no código.

## Lembrete só no dia que o ciclo pede

- Decisão: o alarme do horário configurado dispara no próximo dia de tomada, placebo ou pausa. Antes da âncora e em dia de intervalo, não. Na pausa, o mesmo horário avisa quantos dias faltam para a próxima cartela (no esquema periódico, para retomar o uso). Placebo continua lembrando a tomada, porque o comprimido ainda é tomado.
- Problema: o alarme era o próximo horário do relógio, todo dia, mesmo com a cartela começando depois e mesmo na pausa.
- Alternativas: calar também o placebo. Rejeitada porque a cartela com placebos pede que eles sejam tomados. Calar a pausa. Rejeitada pelo pedido de 2026-12-02, que quer o aviso da contagem.
- Motivo: pedido de 2026-12-02. A conta ficou em `CycleCalculator.nextReminderOccasion`, para a tela e o alarme não divergirem.
- Consequência: não voltar a agendar o lembrete para todo dia civil. Mudar o texto da pausa ou tratar placebo como silêncio exige decisão nova.

## Memória de agentes dentro do repositório

- Decisão: contexto persistente em `docs/ai-context/`, instruções em `AGENTS.md` e regras sempre aplicadas em `.cursor/rules/`.
- Problema: o histórico de uma conversa não chega na conversa seguinte.
- Alternativas: só regras do Cursor, ou só um arquivo. A divisão separa identidade, arquitetura, estado, histórico, decisões, pendências e bastão.
- Motivo: pedido de 2026-12-02. As regras apontam para os documentos em vez de copiar o texto inteiro, porque regra `alwaysApply` entra em toda conversa.
- Consequência: sessão que muda comportamento do app atualiza o bastão e o documento dono da informação. Não duplicar o README nem o fluxo Git.
