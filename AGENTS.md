# Instruções para agentes

Este projeto guarda memória no próprio repositório. Uma conversa nova não herda o chat anterior. Ela herda os arquivos abaixo e o código.

As regras em `.cursor/rules/` repetem só o mínimo para o Cursor aplicar isso em toda conversa. O procedimento completo está aqui, de propósito, para servir também fora do Cursor.

## Onde está a memória

| Arquivo | Função |
| --- | --- |
| [docs/ai-context/PROJECT.md](docs/ai-context/PROJECT.md) | Identidade do produto |
| [docs/ai-context/ARCHITECTURE.md](docs/ai-context/ARCHITECTURE.md) | Mapa técnico |
| [docs/ai-context/DEVELOPMENT_STATUS.md](docs/ai-context/DEVELOPMENT_STATUS.md) | Retrato atual |
| [docs/ai-context/HANDOFF.md](docs/ai-context/HANDOFF.md) | Bastão da última sessão |
| [docs/ai-context/PENDING_TASKS.md](docs/ai-context/PENDING_TASKS.md) | O que ainda falta, com evidência |
| [docs/ai-context/DECISIONS.md](docs/ai-context/DECISIONS.md) | Decisões já tomadas |
| [docs/ai-context/DEVELOPMENT_LOG.md](docs/ai-context/DEVELOPMENT_LOG.md) | Histórico das sessões |

Não copie o mesmo fato para vários arquivos. Atualize o arquivo dono daquele fato.

Documentos que já existiam e continuam valendo: [README](README.md), [CONTRIBUTING](CONTRIBUTING.md), [docs/fluxo-de-desenvolvimento.md](docs/fluxo-de-desenvolvimento.md), [docs/ambientes-e-segredos.md](docs/ambientes-e-segredos.md), [docs/publicacao-e-rollback.md](docs/publicacao-e-rollback.md), [FIREBASE_SETUP.md](FIREBASE_SETUP.md), [SECURITY.md](SECURITY.md), [CHANGELOG.md](CHANGELOG.md).

## Início de sessão

Faça isto antes de implementar:

1. Leia este arquivo.
2. Leia `PROJECT.md`, `ARCHITECTURE.md`, `DEVELOPMENT_STATUS.md`, `HANDOFF.md` e `PENDING_TASKS.md`.
3. Leia `DECISIONS.md` antes de mudar arquitetura, persistência, sync, release ou fluxo Git.
4. Leia `DEVELOPMENT_LOG.md` só quando precisar do que aconteceu numa sessão antiga.
5. Identifique a última atividade e qualquer trabalho interrompido no `HANDOFF.md`.
6. Rode `git status` e veja a branch atual. Não descarte, reverta, mova nem edite alteração que você não tenha criado nesta tarefa. Não use `git reset`, `git checkout` para jogar fora mudanças, nem `git clean`.
7. Abra o código citado pela documentação antes de confiar nela. Se documento e código divergirem, o código manda. Corrija o documento depois de entender a divergência, antes de construir em cima do texto errado.
8. Não trate uma tarefa como pronta só porque o `HANDOFF.md` diz que está pronta.
9. Só então execute o pedido.

## Como ler o HANDOFF

Ele responde: quando foi a última sessão, o que ela fez, quais arquivos tocou, o que decidiu, o que testou, o que parou no meio e qual é o próximo passo seguro. Se um item disser que um teste não rodou, não escreva que o teste passou.

## Como atualizar

Ao terminar uma atividade importante, ou quando pedirem para parar:

- Reescreva `HANDOFF.md` com o estado desta sessão. O conteúdo anterior que precisar sobreviver vai para o `DEVELOPMENT_LOG.md`, não se perde.
- Acrescente uma entrada no topo do `DEVELOPMENT_LOG.md`. Não apague entradas.
- Ajuste `DEVELOPMENT_STATUS.md` se o retrato mudou.
- Acrescente decisão nova em `DECISIONS.md` quando a escolha restringir sessões futuras. Se mudar uma decisão antiga, registre a nova e o motivo. Não finja que a antiga nunca existiu.
- Atualize `PENDING_TASKS.md`: tire só o que foi verificado no código; não adicione tarefa sem evidência.
- Atualize `PROJECT.md` ou `ARCHITECTURE.md` só se identidade ou estrutura tiverem mudado.

Antes de marcar algo como concluído: confirme que a implementação existe, rode os testes que a mudança pede e, se o build for relevante, rode o build. Escreva o que foi executado e o que não foi. Trabalho pela metade fica descrito com o ponto em que parou.

Não registre teste que não rodou. Não descreva pipeline verde sem ter visto o resultado.

## Git

Siga [docs/fluxo-de-desenvolvimento.md](docs/fluxo-de-desenvolvimento.md). Sem commit, push ou troca de branch sem pedido explícito. Sem commit direto em `main` ou `develop`. Mensagem curta no imperativo, com tipo na frente (`feat`, `fix`, `docs`, `chore`, e os demais tipos daquele documento).

Esta memória deve ser versionada. Ela não está no `.gitignore`.

## Entrega para o próximo agente

O próximo agente não verá este chat. O bastão precisa bastar: arquivos tocados, comandos, cuidados e o que falta. Deixe a frase de continuidade do `HANDOFF.md` coerente com o que você realmente fez.
