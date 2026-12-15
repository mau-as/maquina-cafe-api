# Relatório de qualidade

**Projeto:** Máquina de Café — API REST

**Stack:** Java 17, Spring Boot, Spring Data JPA, PostgreSQL 19

**Data desta revisão:** 14/12/2026

## Escopo e arquitetura

A aplicação expõe operações REST para consultar produtos e estado da máquina, inserir crédito, criar e cancelar pedidos, além de funções de operador para estoque, manutenção, limpeza e relatórios. As regras ficam no serviço de domínio, os controllers tratam HTTP, DTOs definem os contratos e Spring Data JPA persiste o estado. A decisão de arquitetura e o diagrama estão em `DECISOES_PROJETO.md` e `DIAGRAMA_COMPONENTES.md`.

## Verificações

| Verificação | Evidência disponível | Resultado |
|---|---|---|
| Testes automatizados | `target/surefire-reports`, execução limpa mais recente | 42 testes passaram; 0 falhas, 0 erros e 0 ignorados. |
| JaCoCo — instruções | `target/site/jacoco/jacoco.xml`, execução limpa mais recente | 79,6% (1.298 cobertas de 1.630), acima do mínimo de 75%. |
| JaCoCo — branches | `target/site/jacoco/jacoco.xml`, execução limpa mais recente | 68,9% (62 cobertos de 90). |
| Checkstyle | `mvn -B checkstyle:check spotbugs:check`, nesta revisão | 0 violações. |
| SpotBugs | `mvn -B checkstyle:check spotbugs:check`, nesta revisão | 0 alertas e 0 erros. |

## Limitação da evidência de cobertura

Os resultados acima vieram de uma execução limpa relatada pelo aluno e foram conferidos nos relatórios Surefire e JaCoCo gerados no projeto. A cobertura de instruções ultrapassa o limite de 75% configurado no build. Os testes de integração usam H2 em memória; não precisam do PostgreSQL local.

Para reproduzir com JDK 17 e Maven, execute na raiz:

```powershell
mvn clean verify
```

O build falha se a cobertura de instruções ficar abaixo de 75%. Confira `target/site/jacoco/index.html` e guarde a saída do Maven junto à entrega.

## Itens acadêmicos a completar pelo grupo

- Preencher a declaração individual com os nomes e contribuições reais.
- Registrar o histórico real de commits/participantes exigido pela disciplina.
- Gravar e entregar o vídeo de demonstração seguindo `ROTEIRO_VIDEO.md`.
- Anexar à entrega a saída de `mvn clean verify` e o relatório JaCoCo atual.

Este relatório não atribui contribuições, commits ou resultados finais que não foram verificados.
