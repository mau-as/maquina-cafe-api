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

## Evidências a guardar

- Saída completa de `mvn clean test` e `mvn verify`.
- Relatório `target/site/jacoco/index.html`.
- Saída de Checkstyle e SpotBugs, caso esses comandos sejam executados.
- Identificação do commit avaliado.

Não registrar percentuais, quantidade de testes ou resultados de ferramentas sem consultar a saída correspondente.
