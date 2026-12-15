# Execução dos testes e análise estática

## Ambiente

- Java: JDK 17
- Build: Maven
- Banco de dados de execução: PostgreSQL 19 (Windows local na porta 5433; Docker Compose na porta 5434)
- Banco de dados dos testes de integração: H2 em memória

Execute os comandos na raiz do projeto:

```bash
mvn clean test
mvn verify
mvn checkstyle:check
mvn spotbugs:check
```

O conjunto contém testes unitários de domínio e serviço, testes de controller e testes de integração HTTP. O banco de teste é isolado do PostgreSQL usado na execução normal.

A regra JaCoCo configurada no `pom.xml` exige pelo menos 75% de cobertura de instruções no projeto (contador `INSTRUCTION`, elemento `BUNDLE`). O comando `mvn verify` executa essa verificação; se o build terminar com `BUILD SUCCESS`, o limite configurado foi atendido.

## Resultados registrados

Na execução limpa de entrega, `mvn clean verify` terminou com sucesso: 42 testes passaram, sem falhas, erros ou testes ignorados. O JaCoCo registrou 79,6% de cobertura de instruções e 68,9% de branches. Checkstyle reportou 0 violações e SpotBugs reportou 0 alertas e 0 erros. Os detalhes estão em `RELATORIO_QUALIDADE.md`.

## Evidências a guardar

- Saída completa de `mvn clean test` e `mvn verify`.
- Relatório `target/site/jacoco/index.html`.
- Saída de Checkstyle e SpotBugs, caso esses comandos sejam executados.
- Identificação do commit avaliado.

O arquivo `RELATORIO_QUALIDADE.md` registra os resultados medidos; os relatórios completos ficam em `target/site/jacoco` e `target/surefire-reports` após a execução.
