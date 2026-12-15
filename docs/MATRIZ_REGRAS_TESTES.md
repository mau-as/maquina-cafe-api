# Matriz de rastreabilidade — regras de negócio e validação

| Regra | Comportamento esperado | Como demonstrar |
|---|---|---|
| RN01 | Aceitar somente valores definidos e saldo até R$ 50,00 | Crédito válido, valor inválido e tentativa de ultrapassar limite |
| RN02 | Pedido somente em PRONTA, com saldo e estoque | Pedido válido; máquina ocupada; saldo insuficiente; estoque insuficiente |
| RN03 | Debitar preço e ingredientes ao aceitar | Consultar crédito e estoque antes/depois do pedido |
| RN04 | EM_PREPARO até horário previsto e depois CONCLUIDO | Consultar antes e depois da duração da receita |
| RN05 | Cancelar apenas EM_PREPARO; estornar preço sem repor ingredientes | Cancelar pedido e comparar crédito/estoque |
| RN06 | Devolver todo o saldo e zerar crédito | Inserir crédito, pedir troco e consultar status |
| RN07 | Após 30 preparos concluídos, exigir limpeza | Teste de serviço/integrado com 30 conclusões e limpeza |
| RN08 | Manutenção somente a partir de PRONTA ou AGUARDANDO_LIMPEZA | Tentar entrar em manutenção nos estados permitidos e bloqueados |
| RN09 | Reabastecer apenas em manutenção e respeitar capacidade | Reabastecer em manutenção; testar excesso e fora de manutenção |
| RN10 | Alterar preço para valor positivo e indicar disponibilidade | Atualizar preço e consultar cardápio com estoque baixo |
| RN11 | Operações do operador exigem token | Chamada sem token, token incorreto e token válido |
| RN12 | Relatório por período com quantidade/faturamento; cancelados excluídos | Gerar vendas concluídas e canceladas e consultar período |

## Como usar esta matriz

A matriz relaciona as regras de negócio a cenários adequados para teste ou demonstração. Os resultados da suíte automatizada estão em `RELATORIO_QUALIDADE.md`; a matriz descreve os cenários e não substitui os relatórios gerados pelo Maven e pelo JaCoCo.
