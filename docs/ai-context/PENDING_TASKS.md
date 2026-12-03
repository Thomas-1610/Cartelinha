# Tarefas pendentes

Só entram itens com evidência no código ou num comentário do repositório. Não há backlog de produto escrito. Prioridade abaixo é técnica, não um compromisso de release.

## Funcionalidades

Nenhuma funcionalidade pedida e não iniciada foi encontrada. Sem `TODO` de feature no código em 2026-12-02.

## Correções

Nenhuma correção aberta identificada. O crash de abertura do release está no CHANGELOG como corrigido na 1.0.1.

## Melhorias

Nenhuma melhoria de produto foi registrada pelo projeto.

## Refatorações

- Pacote `com.example.cartelinha` no namespace, `applicationId` e teste instrumentado. Evidência: `app/build.gradle.kts` e `ExampleInstrumentedTest`. Prioridade baixa. Dependência: trocar o id publica outro aplicativo na loja ou no aparelho; não fazer sem pedido. Pronto quando o id novo estiver no Gradle, no teste e nos docs que citam o id antigo, e um build debug gerar o pacote novo.

## Segurança

- Regras do Firestore marcadas no próprio arquivo como protótipo a revisar antes de distribuição ampla. Evidência: comentário em `firebase/firestore.rules`. Prioridade média se o app for compartilhado fora do grupo atual. Pronto quando as regras deixarem de ser descritas como protótipo e a revisão estiver anotada em `DECISIONS.md`. Não tratar o comentário como prova de uma falha explorável específica; esta sessão não fez auditoria.

## Desempenho

Nenhum problema de desempenho medido no repositório.

## Infraestrutura

- Room versão 1 com `exportSchema = false` e sem migration. Evidência: `CartelinhaDatabase.kt`. Prioridade média antes da próxima mudança de entidade. Pronto quando `exportSchema` estiver ligado, o schema versionado e qualquer mudança de versão tiver migration testada. Até lá, não alterar entidades como se o banco pudesse ser recriado.

## DevOps

Nenhuma lacuna de workflow foi medida. A última execução no GitHub não foi consultada. Não listar "pipeline quebrada" sem um log.

## Documentação

- A memória desta pasta ainda não está num commit. Evidência: criada em 2026-12-02 com o working tree antes limpo, e a sessão foi instruída a não commitar. Pronto quando os arquivos entrarem num commit autorizado, em branch permitida pelo fluxo, sem misturar mudança de aplicativo.

## Fora desta lista de propósito

`ExampleUnitTest` não verifica o app. Isso é fato, não uma tarefa obrigatória. Só vira tarefa se alguém pedir para remover o teste de exemplo ou substituí-lo.
