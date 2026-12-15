# Execução dos testes e análise estática

Execute na raiz do repositório, com JDK 21 e Maven instalados:

```bash
mvn clean test
mvn verify
mvn checkstyle:check
mvn spotbugs:check
```

O conjunto contém testes unitários de domínio e serviço, além de testes de integração HTTP com banco H2 em memória. O banco de teste é isolado do PostgreSQL usado na execução normal.

## Evidências a guardar

- Saída do comando `mvn clean verify`.
- Relatório `target/site/jacoco/index.html`.
- Saída de Checkstyle e SpotBugs.
- Identificação do commit avaliado.

A regra JaCoCo do build exige pelo menos 75% de cobertura de instruções. Se o build falhar nessa etapa, ampliar os testes e repetir a medição. Não reduzir a meta nem registrar uma cobertura estimada.
