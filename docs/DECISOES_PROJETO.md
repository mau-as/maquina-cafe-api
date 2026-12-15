# Documento de projeto — decisões de arquitetura

## Arquitetura
A aplicação foi dividida em controllers, services, repositories, models, DTOs e tratamento de exceções. Os controllers traduzem HTTP; `MachineService` coordena as regras; repositories isolam persistência JPA; entidades representam os dados persistidos.

## Persistência
PostgreSQL mantém cardápio, estoque, estado da máquina e pedidos entre reinicializações. A inicialização cria os dados de referência somente quando as tabelas estão vazias.

## Padrão de projeto: Repository
**Problema:** a lógica de negócio não deve depender de SQL ou detalhes do ORM. **Solução:** interfaces Spring Data JPA concentram operações de persistência. **Benefícios:** separação de responsabilidades, facilidade de teste e menor acoplamento. **Custos:** interfaces e abstrações adicionais; para este escopo, o custo é baixo e a solução é adequada.

## Padrão considerado: State
Os estados são representados por enum e as transições ficam centralizadas no serviço de domínio. Uma implementação polimórfica completa do padrão State foi considerada desnecessária para quatro estados e regras simples; o enum evita complexidade excessiva. A decisão deve ser revista se surgirem muitos estados ou comportamentos específicos.

## Diagrama de componentes
```mermaid
flowchart TD
  C[Cliente HTTP / Postman] --> CT[Controllers]
  CT --> S[MachineService]
  S --> R[Repositories Spring Data JPA]
  R --> DB[(PostgreSQL)]
  CT --> EH[ApiExceptionHandler]
```

## Limitações a validar
A implementação precisa ser executada e testada no ambiente de entrega. Deve-se conferir especialmente concorrência, autenticação, cálculo do status após o término do preparo e consistência do relatório.
