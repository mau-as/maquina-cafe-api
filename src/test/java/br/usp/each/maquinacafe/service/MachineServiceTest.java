package br.usp.each.maquinacafe.service;

import br.usp.each.maquinacafe.exception.ApiException;
import br.usp.each.maquinacafe.model.MachineState;
import br.usp.each.maquinacafe.model.MachineStatus;
import br.usp.each.maquinacafe.model.Ingredient;
import br.usp.each.maquinacafe.model.InventoryItem;
import br.usp.each.maquinacafe.model.Product;
import org.springframework.test.util.ReflectionTestUtils;
import br.usp.each.maquinacafe.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MachineServiceTest {
    private ProductRepository products;
    private InventoryRepository inventory;
    private MachineStateRepository states;
    private OrderRepository orders;
    private MachineService service;

    @BeforeEach void setUp() {
        products = mock(ProductRepository.class); inventory = mock(InventoryRepository.class);
        states = mock(MachineStateRepository.class); orders = mock(OrderRepository.class);
        when(states.lockState()).thenReturn(Optional.of(new MachineState()));
        when(orders.findAll()).thenReturn(java.util.List.of());
        service = new MachineService(products, inventory, states, orders);
    }

    @Test void acceptsValidCreditAndUpdatesBalance() {
        var result = service.addCredit(new BigDecimal("10.00"));
        assertEquals(new BigDecimal("10.00"), result.get("credito"));
    }

    @Test void rejectsUnsupportedCreditValue() {
        ApiException error = assertThrows(ApiException.class, () -> service.addCredit(new BigDecimal("3.00")));
        assertEquals("VALOR_NAO_ACEITO", error.getCode());
    }

    @Test void rejectsCreditAboveFiftyReais() {
        MachineState state = new MachineState(); state.setCredit(new BigDecimal("40.00"));
        when(states.lockState()).thenReturn(Optional.of(state));
        ApiException error = assertThrows(ApiException.class, () -> service.addCredit(new BigDecimal("20.00")));
        assertEquals("LIMITE_CREDITO", error.getCode());
        assertEquals(new BigDecimal("40.00"), state.getCredit());
    }
    @Test void refundsEntireRemainingCredit() {
        MachineState state = new MachineState();
        state.setCredit(new BigDecimal("7.50"));
        when(states.lockState()).thenReturn(Optional.of(state));
        var result = service.refund();
        assertEquals(new BigDecimal("7.50"), result.get("valorDevolvido"));
        assertEquals(BigDecimal.ZERO, state.getCredit());
    }

    @Test void rejectsOrderWhenMachineIsNotReady() {
        MachineState state = new MachineState();
        state.setStatus(MachineStatus.MANUTENCAO);
        when(states.lockState()).thenReturn(Optional.of(state));
        ApiException error = assertThrows(ApiException.class, () -> service.change(1L, 0));
        assertEquals("MAQUINA_INDISPONIVEL", error.getCode());
    }

    @Test void rejectsInvalidSugarPortions() {
        when(products.findById(1L)).thenReturn(Optional.of(
                new Product(1L, "Expresso", new BigDecimal("4.00"), 40, 8, 0, 0, 5)));
        ApiException error = assertThrows(ApiException.class, () -> service.change(1L, 4));
        assertEquals("DADOS_INVALIDOS", error.getCode());
    }

    @Test void entersMaintenanceFromReadyState() {
        MachineState state = new MachineState();
        when(states.lockState()).thenReturn(Optional.of(state));
        var result = service.maintenance(true);
        assertEquals(MachineStatus.MANUTENCAO, result.get("estado"));
    }

    @Test void refusesMaintenanceWhilePreparing() {
        MachineState state = new MachineState();
        state.setStatus(MachineStatus.PREPARANDO);
        when(states.lockState()).thenReturn(Optional.of(state));
        // Simula um pedido que continua efetivamente em preparo.
        br.usp.each.maquinacafe.model.CoffeeOrder activeOrder = mock(br.usp.each.maquinacafe.model.CoffeeOrder.class);
        when(activeOrder.isExpired(any(java.time.LocalDateTime.class))).thenReturn(false);
        when(activeOrder.getStatus()).thenReturn(br.usp.each.maquinacafe.model.OrderStatus.EM_PREPARO);
        when(orders.findAll()).thenReturn(java.util.List.of(activeOrder));
        ApiException error = assertThrows(ApiException.class, () -> service.maintenance(true));
        assertEquals("ESTADO_INVALIDO", error.getCode());
    }

    @Test void recordsCleaningOnlyDuringMaintenance() {
        MachineState state = new MachineState();
        state.setStatus(MachineStatus.MANUTENCAO);
        state.addCompleted();
        when(states.lockState()).thenReturn(Optional.of(state));
        service.clean();
        assertEquals(0, state.getCompletedSinceCleaning());
    }

    @Test void refusesCleaningOutsideMaintenance() {
        ApiException error = assertThrows(ApiException.class, () -> service.clean());
        assertEquals("FORA_MANUTENCAO", error.getCode());
    }

    @Test void changesPriceOnlyToPositiveValue() {
        Product product = new Product(1L, "Expresso", new BigDecimal("4.00"), 40, 8, 0, 0, 5);
        when(products.findById(1L)).thenReturn(Optional.of(product));
        service.price(1L, new BigDecimal("5.25"));
        assertEquals(new BigDecimal("5.25"), product.getPrice());
        ApiException error = assertThrows(ApiException.class, () -> service.price(1L, BigDecimal.ZERO));
        assertEquals("PRECO_INVALIDO", error.getCode());
    }

    @Test void validatesOperatorCredentials() {
        ReflectionTestUtils.setField(service, "operatorUser", "operador");
        ReflectionTestUtils.setField(service, "operatorPassword", "senha");
        ReflectionTestUtils.setField(service, "operatorToken", "token-teste");
        assertEquals("token-teste", service.login("operador", "senha").get("token"));
        ApiException error = assertThrows(ApiException.class, () -> service.login("operador", "errada"));
        assertEquals("NAO_AUTORIZADO", error.getCode());
    }

    @Test void rejectsReportWithEndBeforeStart() {
        var start = java.time.LocalDateTime.of(2026, 12, 14, 12, 0);
        var end = start.minusMinutes(1);
        ApiException error = assertThrows(ApiException.class, () -> service.report(start, end));
        assertEquals("PERIODO_INVALIDO", error.getCode());
    }

    @Test void returnsEmptySalesReportForPeriodWithoutOrders() {
        var start = java.time.LocalDateTime.of(2026, 12, 14, 12, 0);
        var result = service.report(start, start.plusDays(1));
        assertEquals(0, result.get("quantidadeVendida"));
        assertEquals(BigDecimal.ZERO, result.get("faturamentoTotal"));
    }

    @Test void refillsStockOnlyDuringMaintenance() {
        MachineState state = new MachineState();
        state.setStatus(MachineStatus.MANUTENCAO);
        InventoryItem water = new InventoryItem(Ingredient.AGUA, 1000, 2000, 400);
        when(states.lockState()).thenReturn(Optional.of(state));
        when(inventory.findById(Ingredient.AGUA)).thenReturn(Optional.of(water));
        service.refill(Ingredient.AGUA, 500);
        assertEquals(1500, water.getQuantity());
    }

    @Test void returnsMenuWithAvailabilityBasedOnInventory() {
        Product product = new Product(1L, "Expresso", new BigDecimal("4.00"), 40, 8, 0, 0, 5);
        when(products.findAll()).thenReturn(java.util.List.of(product));
        when(inventory.findById(any())).thenReturn(Optional.empty());
        var menu = service.menu();
        assertEquals(1, menu.size());
        assertFalse((Boolean) menu.get(0).get("disponivel"));
    }

    @Test void rejectsOrderForUnknownProduct() {
        ApiException error = assertThrows(ApiException.class, () -> service.change(99L, 0));
        assertEquals("BEBIDA_INEXISTENTE", error.getCode());
    }

    @Test void rejectsOrderWhenCreditIsInsufficient() {
        when(products.findById(1L)).thenReturn(Optional.of(
                new Product(1L, "Expresso", new BigDecimal("4.00"), 40, 8, 0, 0, 5)));
        ApiException error = assertThrows(ApiException.class, () -> service.change(1L, 0));
        assertEquals("CREDITO_INSUFICIENTE", error.getCode());
    }

    @Test void rejectsOrderWhenAnIngredientIsMissing() {
        MachineState state = new MachineState();
        state.setCredit(new BigDecimal("10.00"));
        when(states.lockState()).thenReturn(Optional.of(state));
        when(products.findById(1L)).thenReturn(Optional.of(
                new Product(1L, "Expresso", new BigDecimal("4.00"), 40, 8, 0, 0, 5)));
        when(inventory.findById(Ingredient.AGUA)).thenReturn(Optional.of(
                new InventoryItem(Ingredient.AGUA, 0, 2000, 400)));
        ApiException error = assertThrows(ApiException.class, () -> service.change(1L, 0));
        assertEquals("ESTOQUE_INSUFICIENTE", error.getCode());
    }

    @Test void refusesRefillOutsideMaintenance() {
        ApiException error = assertThrows(ApiException.class, () -> service.refill(Ingredient.AGUA, 10));
        assertEquals("FORA_MANUTENCAO", error.getCode());
    }

    @Test void rejectsPriceForUnknownProduct() {
        ApiException error = assertThrows(ApiException.class,
                () -> service.price(99L, new BigDecimal("5.00")));
        assertEquals("BEBIDA_INEXISTENTE", error.getCode());
    }

    @Test void refusesLeavingMaintenanceWhenMachineIsNotInMaintenance() {
        ApiException error = assertThrows(ApiException.class, () -> service.maintenance(false));
        assertEquals("NAO_EM_MANUTENCAO", error.getCode());
    }

    @Test void menuMarksProductAvailableWhenEveryIngredientIsPresent() {
        Product product = new Product(1L, "Expresso", new BigDecimal("4.00"), 40, 8, 0, 0, 5);
        when(products.findAll()).thenReturn(java.util.List.of(product));
        when(inventory.findById(Ingredient.AGUA)).thenReturn(Optional.of(new InventoryItem(Ingredient.AGUA, 100, 2000, 400)));
        when(inventory.findById(Ingredient.CAFE)).thenReturn(Optional.of(new InventoryItem(Ingredient.CAFE, 100, 500, 100)));
        when(inventory.findById(Ingredient.LEITE)).thenReturn(Optional.of(new InventoryItem(Ingredient.LEITE, 100, 1000, 200)));
        when(inventory.findById(Ingredient.CHOCOLATE)).thenReturn(Optional.of(new InventoryItem(Ingredient.CHOCOLATE, 100, 400, 80)));
        when(inventory.findById(Ingredient.ACUCAR)).thenReturn(Optional.of(new InventoryItem(Ingredient.ACUCAR, 100, 300, 60)));
        when(inventory.findById(Ingredient.COPOS)).thenReturn(Optional.of(new InventoryItem(Ingredient.COPOS, 10, 50, 10)));
        assertTrue((Boolean) service.menu().get(0).get("disponivel"));
    }

}
