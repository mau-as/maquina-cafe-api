# Máquina de Café — API REST

Projeto acadêmico de Engenharia de Sistemas de Informação (USP EACH), implementado em Java 17, Spring Boot 3, Spring Data JPA e PostgreSQL.

## 1. Requisitos locais

- JDK 17 ou superior
- Maven 3.9 ou superior
- Docker com Docker Compose (ou PostgreSQL 17 instalado)

## 2. Executar

No Windows, abra o terminal na pasta do projeto. O arquivo `executar.bat` sobe o banco e inicia a API; também é possível executar os comandos abaixo manualmente.

Na raiz do projeto:

```bash
docker compose up -d
mvn spring-boot:run
```

A API fica em `http://localhost:8080`. A documentação interativa fica em `http://localhost:8080/swagger-ui.html` e o documento OpenAPI em `http://localhost:8080/v3/api-docs`.

Para encerrar a API, use `Ctrl+C`. Para parar o banco sem apagar os dados:

```bash
docker compose down
```

Para apagar também os dados persistidos (operação destrutiva):

```bash
docker compose down -v
```

## 3. Configuração

As configurações podem ser sobrescritas por variáveis de ambiente:

| Variável | Padrão local | Uso |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/maquina_cafe` | URL JDBC |
| `DB_USER` | `maquina` | Usuário do banco |
| `DB_PASSWORD` | `maquina_dev` | Senha do banco |
| `OPERATOR_USER` | `operador` | Usuário do operador |
| `OPERATOR_PASSWORD` | `troque-esta-senha` | Senha local do operador |
| `OPERATOR_TOKEN` | `dev-token-change-me` | Token local de operador |

Os valores padrão são exclusivamente para desenvolvimento local. Configure credenciais próprias antes de publicar ou demonstrar em ambiente compartilhado.

## 4. Endpoints

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| GET | `/produtos` | Cliente | Cardápio, preços, duração e disponibilidade |
| GET | `/status` | Cliente | Estado, crédito e preparos desde a limpeza |
| POST | `/credito` | Cliente | Insere uma cédula/moeda aceita |
| POST | `/troco` | Cliente | Devolve todo o crédito restante |
| POST | `/pedidos` | Cliente | Cria pedido com produto e açúcar |
| GET | `/pedidos/{id}` | Cliente | Consulta pedido e status |
| POST | `/pedidos/{id}/cancelar` | Cliente | Cancela pedido ainda em preparo |
| POST | `/operador/login` | Público | Valida credenciais e retorna token |
| GET | `/operador/estoque` | Operador | Consulta reservatórios e alertas |
| POST | `/operador/estoque/reabastecer` | Operador | Reabastece durante manutenção |
| PUT | `/operador/produtos/{id}/preco` | Operador | Altera preço |
| POST | `/operador/manutencao` | Operador | Entra ou sai da manutenção |
| POST | `/operador/limpeza` | Operador | Registra limpeza em manutenção |
| GET | `/operador/relatorio?inicio=...&fim=...` | Operador | Quantidade e faturamento por período |

Nas rotas de operador, enviar `Authorization: Bearer <token>`. O token é retornado no login.

## 5. Exemplo de fluxo

```bash
# Consultar cardápio
curl http://localhost:8080/produtos

# Inserir R$ 10,00
curl -X POST http://localhost:8080/credito \
  -H 'Content-Type: application/json' -d '{"valor":10.00}'

# Pedir cappuccino (produto 4) com duas porções de açúcar
curl -X POST http://localhost:8080/pedidos \
  -H 'Content-Type: application/json' -d '{"produtoId":4,"acucar":2}'

# Consultar o pedido após o tempo de preparo
curl http://localhost:8080/pedidos/1

# Devolver o crédito restante
curl -X POST http://localhost:8080/troco
```

O preparo é simulado com `previsaoTermino`. Ao consultar status/pedido ou iniciar operações que atualizam o estado, a aplicação verifica se o tempo terminou e efetiva a conclusão, sem depender de timer em memória.

## 6. Regras implementadas

- Crédito aceita somente R$ 0,50, 1,00, 2,00, 5,00, 10,00 e 20,00; saldo máximo de R$ 50,00.
- Pedido exige máquina pronta, saldo suficiente, açúcar entre 0 e 3 e estoque de todos os itens, inclusive copo.
- Preço é debitado e ingredientes são consumidos no aceite do pedido.
- Cancelamento em preparo devolve o preço ao crédito, mas não devolve ingredientes.
- A cada 30 preparos concluídos, a máquina exige limpeza.
- Reabastecimento e limpeza exigem modo de manutenção.
- Preços precisam ser maiores que zero; reabastecimento não pode exceder capacidade.
- Rotas de operador exigem token.
- Relatórios consideram apenas pedidos concluídos.

## 7. Testes e qualidade

```bash
mvn test
mvn verify
mvn checkstyle:check
mvn spotbugs:check
```

Os testes de integração usam H2 em memória e não precisam do PostgreSQL. O relatório JaCoCo é gerado em `target/site/jacoco/index.html`. O build contém uma regra de cobertura mínima de 75% de instruções. **A meta só deve ser declarada atendida após `mvn verify` concluir com sucesso e o relatório ser conferido.**

## 8. Estrutura

```text
src/main/java/br/usp/each/maquinacafe/
├── config/       # inicialização e configuração
├── controller/   # endpoints HTTP
├── dto/          # contratos de entrada
├── exception/   # erros padronizados
├── model/        # entidades e enums de domínio
├── repository/   # persistência Spring Data JPA
└── service/      # regras de negócio
src/test/java/    # testes automatizados
 docs/            # decisões, exemplos e documentos de entrega
```

## 9. Antes da entrega

1. Executar os comandos de testes e qualidade em uma máquina com Maven e Docker.
2. Corrigir falhas e registrar os resultados reais no relatório de qualidade.
3. Importar `docs/COLECAO_POSTMAN.json` no Postman e demonstrar o fluxo.
4. Gerar o diagrama final a partir da arquitetura efetivamente entregue.
5. Registrar commits reais de cada participante e preencher a declaração individual.
6. Gravar o vídeo seguindo `docs/ROTEIRO_VIDEO.md`.

Não preencher métricas, commits ou participação com dados fictícios.
