# Diagrama de componentes

```mermaid
flowchart LR
    Client[Postman / curl / Swagger] --> Controller[MachineController]
    Controller --> Service[MachineService]
    Service --> ProductRepo[ProductRepository]
    Service --> InventoryRepo[InventoryRepository]
    Service --> StateRepo[MachineStateRepository]
    Service --> OrderRepo[OrderRepository]
    ProductRepo --> DB[(PostgreSQL)]
    InventoryRepo --> DB
    StateRepo --> DB
    OrderRepo --> DB
    Controller --> Advice[ApiExceptionHandler]
```

# Diagrama de domínio simplificado

```mermaid
classDiagram
    class Product {
      Long id
      String name
      BigDecimal price
      int preparationSeconds
    }
    class InventoryItem {
      Ingredient ingredient
      int quantity
      int capacity
      int lowThreshold
    }
    class MachineState {
      Long id
      BigDecimal credit
      MachineStatus status
      int completedSinceCleaning
    }
    class CoffeeOrder {
      Long id
      int sugarPortions
      OrderStatus status
      BigDecimal chargedPrice
      LocalDateTime expectedFinish
    }
    CoffeeOrder --> Product
    MachineState --> MachineStatus
    CoffeeOrder --> OrderStatus
    InventoryItem --> Ingredient
```
