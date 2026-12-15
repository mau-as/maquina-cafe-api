package br.usp.each.maquinacafe.service;

import br.usp.each.maquinacafe.exception.ApiException;
import br.usp.each.maquinacafe.model.CoffeeOrder;
import br.usp.each.maquinacafe.model.Ingredient;
import br.usp.each.maquinacafe.model.InventoryItem;
import br.usp.each.maquinacafe.model.MachineState;
import br.usp.each.maquinacafe.model.MachineStatus;
import br.usp.each.maquinacafe.model.OrderStatus;
import br.usp.each.maquinacafe.model.Product;
import br.usp.each.maquinacafe.repository.InventoryRepository;
import br.usp.each.maquinacafe.repository.MachineStateRepository;
import br.usp.each.maquinacafe.repository.OrderRepository;
import br.usp.each.maquinacafe.repository.ProductRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MachineService {
    private static final Set<BigDecimal> ACCEPTED_CREDIT_VALUES = Set.of(
            new BigDecimal("0.50"),
            new BigDecimal("1.00"),
            new BigDecimal("2.00"),
            new BigDecimal("5.00"),
            new BigDecimal("10.00"),
            new BigDecimal("20.00"));

    private final ProductRepository products;
    private final InventoryRepository inventory;
    private final MachineStateRepository states;
    private final OrderRepository orders;

    @Value("${operator.username}")
    private String operatorUser;

    @Value("${operator.password}")
    private String operatorPassword;

    @Value("${operator.token}")
    private String operatorToken;

    public MachineService(
            ProductRepository products,
            InventoryRepository inventory,
            MachineStateRepository states,
            OrderRepository orders) {
        this.products = products;
        this.inventory = inventory;
        this.states = states;
        this.orders = orders;
    }

    @Transactional
    public void initialize() {
        if (products.count() == 0) {
            products.saveAll(List.of(
                    new Product(1L, "Café expresso", new BigDecimal("4.00"), 40, 8, 0, 0, 5),
                    new Product(2L, "Café longo", new BigDecimal("4.50"), 120, 8, 0, 0, 8),
                    new Product(3L, "Café com leite", new BigDecimal("6.00"), 40, 8, 150, 0, 10),
                    new Product(4L, "Cappuccino", new BigDecimal("6.50"), 40, 8, 100, 5, 12),
                    new Product(5L, "Chocolate quente", new BigDecimal("7.00"), 50, 0, 120, 30, 12)));
        }

        if (inventory.count() == 0) {
            inventory.saveAll(List.of(
                    new InventoryItem(Ingredient.AGUA, 2000, 2000, 400),
                    new InventoryItem(Ingredient.CAFE, 500, 500, 100),
                    new InventoryItem(Ingredient.LEITE, 1000, 1000, 200),
                    new InventoryItem(Ingredient.CHOCOLATE, 400, 400, 80),
                    new InventoryItem(Ingredient.ACUCAR, 300, 300, 60),
                    new InventoryItem(Ingredient.COPOS, 50, 50, 10)));
        }

        if (!states.existsById(1L)) {
            states.save(new MachineState());
        }
    }

    private MachineState locked() {
        return states.lockState().orElseThrow();
    }

    private ApiException error(HttpStatus status, String code, String message) {
        return new ApiException(status, code, message);
    }

    private void refresh(MachineState state) {
        LocalDateTime now = LocalDateTime.now();
        orders.findAll().stream()
                .filter(order -> order.isExpired(now))
                .forEach(order -> {
                    order.complete(now);
                    state.addCompleted();
                    orders.save(order);
                });

        boolean hasActiveOrder = orders.findAll().stream()
                .anyMatch(order -> order.getStatus() == OrderStatus.EM_PREPARO);
        if (state.getStatus() == MachineStatus.PREPARANDO && !hasActiveOrder) {
            state.setStatus(state.getCompletedSinceCleaning() >= 30
                    ? MachineStatus.AGUARDANDO_LIMPEZA
                    : MachineStatus.PRONTA);
        }
        if (state.getCompletedSinceCleaning() >= 30
                && state.getStatus() == MachineStatus.PRONTA) {
            state.setStatus(MachineStatus.AGUARDANDO_LIMPEZA);
        }
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> menu() {
        return products.findAll().stream()
                .map(product -> Map.<String, Object>of(
                        "id", product.getId(),
                        "nome", product.getName(),
                        "preco", product.getPrice(),
                        "tempoPreparo", product.getPreparationSeconds(),
                        "disponivel", available(product, 0)))
                .toList();
    }

    private boolean available(Product product, int sugarPortions) {
        Map<Ingredient, Integer> required = needs(product, sugarPortions);
        return required.entrySet().stream()
                .allMatch(entry -> inventory.findById(entry.getKey())
                        .map(item -> item.getQuantity() >= entry.getValue())
                        .orElse(false));
    }

    private Map<Ingredient, Integer> needs(Product product, int sugarPortions) {
        Map<Ingredient, Integer> required = new EnumMap<>(Ingredient.class);
        required.put(Ingredient.AGUA, product.getWaterMl());
        required.put(Ingredient.CAFE, product.getCoffeeG());
        required.put(Ingredient.LEITE, product.getMilkMl());
        required.put(Ingredient.CHOCOLATE, product.getChocolateG());
        required.put(Ingredient.ACUCAR, sugarPortions * 5);
        required.put(Ingredient.COPOS, 1);
        return required;
    }

    @Transactional
    public Map<String, Object> status() {
        MachineState state = locked();
        refresh(state);
        return Map.of(
                "estado", state.getStatus(),
                "credito", state.getCredit(),
                "preparosDesdeLimpeza", state.getCompletedSinceCleaning());
    }

    @Transactional
    public Map<String, Object> addCredit(BigDecimal amount) {
        MachineState state = locked();
        refresh(state);
        boolean accepted = ACCEPTED_CREDIT_VALUES.stream()
                .anyMatch(value -> value.compareTo(amount) == 0);
        if (!accepted) {
            throw error(
                    HttpStatus.BAD_REQUEST,
                    "VALOR_NAO_ACEITO",
                    "Valor de crédito não aceito.");
        }

        BigDecimal nextCredit = state.getCredit().add(amount);
        if (nextCredit.compareTo(new BigDecimal("50.00")) > 0) {
            throw error(
                    HttpStatus.BAD_REQUEST,
                    "LIMITE_CREDITO",
                    "Crédito acumulado não pode passar de R$ 50,00.");
        }

        state.setCredit(nextCredit);
        return Map.of("credito", nextCredit);
    }

    @Transactional
    public Map<String, Object> change(Long productId, int sugarPortions) {
        MachineState state = locked();
        refresh(state);
        if (state.getStatus() != MachineStatus.PRONTA) {
            throw error(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "MAQUINA_INDISPONIVEL",
                    "Máquina não está pronta.");
        }

        Product product = products.findById(productId)
                .orElseThrow(() -> error(
                        HttpStatus.NOT_FOUND,
                        "BEBIDA_INEXISTENTE",
                        "Bebida inexistente."));
        if (sugarPortions < 0 || sugarPortions > 3) {
            throw error(
                    HttpStatus.BAD_REQUEST,
                    "DADOS_INVALIDOS",
                    "Açúcar deve estar entre 0 e 3.");
        }
        if (state.getCredit().compareTo(product.getPrice()) < 0) {
            throw error(
                    HttpStatus.PAYMENT_REQUIRED,
                    "CREDITO_INSUFICIENTE",
                    "Crédito insuficiente para o pedido.");
        }

        Map<Ingredient, Integer> required = needs(product, sugarPortions);
        for (Map.Entry<Ingredient, Integer> entry : required.entrySet()) {
            InventoryItem item = inventory.findById(entry.getKey()).orElseThrow();
            if (item.getQuantity() < entry.getValue()) {
                throw error(
                        HttpStatus.CONFLICT,
                        "ESTOQUE_INSUFICIENTE",
                        "Estoque insuficiente: " + entry.getKey());
            }
        }
        for (Map.Entry<Ingredient, Integer> entry : required.entrySet()) {
            inventory.findById(entry.getKey()).orElseThrow().remove(entry.getValue());
        }

        state.setCredit(state.getCredit().subtract(product.getPrice()));
        CoffeeOrder order = orders.save(new CoffeeOrder(
                product,
                sugarPortions,
                product.getPrice(),
                LocalDateTime.now()));
        state.setStatus(MachineStatus.PREPARANDO);
        return Map.of(
                "id", order.getId(),
                "produto", product.getName(),
                "acucar", sugarPortions,
                "status", order.getStatus(),
                "preco", product.getPrice(),
                "creditoRestante", state.getCredit(),
                "previsaoTermino", order.getExpectedFinish());
    }

    @Transactional
    public Map<String, Object> getOrder(Long id) {
        MachineState state = locked();
        refresh(state);
        CoffeeOrder order = orders.findById(id)
                .orElseThrow(() -> error(
                        HttpStatus.NOT_FOUND,
                        "PEDIDO_INEXISTENTE",
                        "Pedido inexistente."));
        return Map.of(
                "id", order.getId(),
                "produto", order.getProduct().getName(),
                "status", order.getStatus(),
                "previsaoTermino", order.getExpectedFinish());
    }

    @Transactional
    public Map<String, Object> cancel(Long id) {
        MachineState state = locked();
        refresh(state);
        CoffeeOrder order = orders.findById(id)
                .orElseThrow(() -> error(
                        HttpStatus.NOT_FOUND,
                        "PEDIDO_INEXISTENTE",
                        "Pedido inexistente."));
        if (order.getStatus() != OrderStatus.EM_PREPARO) {
            throw error(
                    HttpStatus.CONFLICT,
                    "PEDIDO_NAO_CANCELAVEL",
                    "Somente pedidos em preparo podem ser cancelados.");
        }

        order.cancel();
        state.setCredit(state.getCredit().add(order.getChargedPrice()));
        state.setStatus(state.getCompletedSinceCleaning() >= 30
                ? MachineStatus.AGUARDANDO_LIMPEZA
                : MachineStatus.PRONTA);
        return Map.of(
                "id", id,
                "status", order.getStatus(),
                "credito", state.getCredit());
    }

    @Transactional
    public Map<String, Object> refund() {
        MachineState state = locked();
        BigDecimal value = state.getCredit();
        state.setCredit(BigDecimal.ZERO);
        return Map.of("valorDevolvido", value, "credito", BigDecimal.ZERO);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> stock() {
        return inventory.findAll().stream()
                .map(item -> Map.<String, Object>of(
                        "item", item.getIngredient(),
                        "atual", item.getQuantity(),
                        "capacidade", item.getCapacity(),
                        "nivelBaixo", item.isLow()))
                .toList();
    }

    @Transactional
    public void refill(Ingredient ingredient, int amount) {
        MachineState state = locked();
        if (state.getStatus() != MachineStatus.MANUTENCAO) {
            throw error(
                    HttpStatus.CONFLICT,
                    "FORA_MANUTENCAO",
                    "Reabastecimento permitido apenas em manutenção.");
        }
        InventoryItem item = inventory.findById(ingredient).orElseThrow();
        item.refill(amount);
    }

    @Transactional
    public void price(Long id, BigDecimal price) {
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw error(
                    HttpStatus.BAD_REQUEST,
                    "PRECO_INVALIDO",
                    "O preço deve ser maior que zero.");
        }

        Product product = products.findById(id)
                .orElseThrow(() -> error(
                        HttpStatus.NOT_FOUND,
                        "BEBIDA_INEXISTENTE",
                        "Bebida inexistente."));
        product.setPrice(price);
    }

    @Transactional
    public Map<String, Object> maintenance(boolean enter) {
        MachineState state = locked();
        refresh(state);
        if (enter) {
            boolean validState = state.getStatus() == MachineStatus.PRONTA
                    || state.getStatus() == MachineStatus.AGUARDANDO_LIMPEZA;
            if (!validState) {
                throw error(
                        HttpStatus.CONFLICT,
                        "ESTADO_INVALIDO",
                        "Não é possível entrar em manutenção neste estado.");
            }
            state.setStatus(MachineStatus.MANUTENCAO);
        } else {
            if (state.getStatus() != MachineStatus.MANUTENCAO) {
                throw error(
                        HttpStatus.CONFLICT,
                        "NAO_EM_MANUTENCAO",
                        "Máquina não está em manutenção.");
            }
            state.setStatus(state.getCompletedSinceCleaning() >= 30
                    ? MachineStatus.AGUARDANDO_LIMPEZA
                    : MachineStatus.PRONTA);
        }
        return Map.of("estado", state.getStatus());
    }

    @Transactional
    public void clean() {
        MachineState state = locked();
        if (state.getStatus() != MachineStatus.MANUTENCAO) {
            throw error(
                    HttpStatus.CONFLICT,
                    "FORA_MANUTENCAO",
                    "Limpeza permitida apenas em manutenção.");
        }
        state.clean();
    }

    public Map<String, Object> login(String user, String password) {
        if (!operatorUser.equals(user) || !operatorPassword.equals(password)) {
            throw error(
                    HttpStatus.UNAUTHORIZED,
                    "NAO_AUTORIZADO",
                    "Usuário ou senha inválidos.");
        }
        return Map.of("token", operatorToken, "tipo", "Bearer");
    }

    @Transactional(readOnly = true)
    public Map<String, Object> report(LocalDateTime start, LocalDateTime end) {
        if (end.isBefore(start)) {
            throw error(
                    HttpStatus.BAD_REQUEST,
                    "PERIODO_INVALIDO",
                    "Data final anterior à inicial.");
        }

        List<CoffeeOrder> sold = orders.findByCreatedAtBetweenAndStatus(
                start,
                end,
                OrderStatus.CONCLUIDO);
        Map<String, Map<String, Object>> byBeverage = new LinkedHashMap<>();
        for (CoffeeOrder order : sold) {
            String name = order.getProduct().getName();
            Map<String, Object> row = byBeverage.computeIfAbsent(
                    name,
                    key -> new LinkedHashMap<>(Map.of(
                            "quantidade", 0,
                            "faturamento", BigDecimal.ZERO)));
            row.put("quantidade", (int) row.get("quantidade") + 1);
            BigDecimal amount = (BigDecimal) row.get("faturamento");
            row.put("faturamento", amount.add(order.getChargedPrice()));
        }

        BigDecimal total = sold.stream()
                .map(CoffeeOrder::getChargedPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return Map.of(
                "quantidadeVendida", sold.size(),
                "faturamentoTotal", total,
                "porBebida", byBeverage);
    }
}
