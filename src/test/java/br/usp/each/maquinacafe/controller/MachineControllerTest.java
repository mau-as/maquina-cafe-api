package br.usp.each.maquinacafe.controller;

import br.usp.each.maquinacafe.dto.Requests.CreditRequest;
import br.usp.each.maquinacafe.dto.Requests.LoginRequest;
import br.usp.each.maquinacafe.dto.Requests.MaintenanceRequest;
import br.usp.each.maquinacafe.dto.Requests.OrderRequest;
import br.usp.each.maquinacafe.dto.Requests.PriceRequest;
import br.usp.each.maquinacafe.dto.Requests.RefillRequest;
import br.usp.each.maquinacafe.exception.ApiException;
import br.usp.each.maquinacafe.model.Ingredient;
import br.usp.each.maquinacafe.service.MachineService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MachineControllerTest {
    private MachineService service;
    private MachineController controller;

    @BeforeEach
    void setUp() {
        service = mock(MachineService.class);
        controller = new MachineController(service, "token-teste");
    }

    @Test
    void delegatesPublicReadAndCreditOperations() {
        when(service.menu()).thenReturn(List.of(Map.of("id", 1L)));
        when(service.status()).thenReturn(Map.of("estado", "PRONTA"));
        when(service.addCredit(new BigDecimal("10.00"))).thenReturn(Map.of("credito", new BigDecimal("10.00")));
        assertEquals(1, ((List<?>) controller.menu()).size());
        assertEquals("PRONTA", asMap(controller.status()).get("estado"));
        assertEquals(new BigDecimal("10.00"), asMap(controller.credit(new CreditRequest(new BigDecimal("10.00")))).get("credito"));
        verify(service).menu();
        verify(service).status();
        verify(service).addCredit(new BigDecimal("10.00"));
    }

    @Test
    void delegatesOrderAndRefundOperations() {
        when(service.refund()).thenReturn(Map.of("valorDevolvido", BigDecimal.ZERO));
        when(service.change(1L, 2)).thenReturn(Map.of("id", 7L));
        when(service.getOrder(7L)).thenReturn(Map.of("id", 7L));
        when(service.cancel(7L)).thenReturn(Map.of("id", 7L));
        assertEquals(BigDecimal.ZERO, asMap(controller.refund()).get("valorDevolvido"));
        assertEquals(7L, asMap(controller.order(new OrderRequest(1L, 2))).get("id"));
        assertEquals(7L, asMap(controller.getOrder(7L)).get("id"));
        assertEquals(7L, asMap(controller.cancel(7L)).get("id"));
        verify(service).refund();
        verify(service).change(1L, 2);
        verify(service).getOrder(7L);
        verify(service).cancel(7L);
    }

    @Test
    void delegatesLoginAndProtectedStockOperations() {
        when(service.login("operador", "senha")).thenReturn(Map.of("token", "token-teste"));
        when(service.stock()).thenReturn(List.of(Map.of("item", "AGUA")));
        assertEquals("token-teste", asMap(controller.login(new LoginRequest("operador", "senha"))).get("token"));
        assertEquals(1, ((List<?>) controller.stock("Bearer token-teste")).size());
        verify(service).login("operador", "senha");
        verify(service).stock();
    }

    @Test
    void rejectsMissingOrInvalidOperatorToken() {
        ApiException missing = assertThrows(ApiException.class, () -> controller.stock(null));
        ApiException invalid = assertThrows(ApiException.class, () -> controller.stock("Bearer errado"));
        assertEquals(HttpStatus.UNAUTHORIZED, missing.getStatus());
        assertEquals("NAO_AUTORIZADO", missing.getCode());
        assertEquals("NAO_AUTORIZADO", invalid.getCode());
        verify(service, never()).stock();
    }

    @Test
    void delegatesRefillAndPriceUpdatesWithOperatorToken() {
        when(service.stock()).thenReturn(List.of());
        Map<String, Object> refill = asMap(controller.refill("Bearer token-teste",
                new RefillRequest(Ingredient.AGUA, 100)));
        Map<String, Object> price = asMap(controller.price("Bearer token-teste", 1L,
                new PriceRequest(new BigDecimal("5.00"))));
        assertEquals("Estoque reabastecido.", refill.get("mensagem"));
        assertEquals("Preço atualizado.", price.get("mensagem"));
        verify(service).refill(Ingredient.AGUA, 100);
        verify(service).price(1L, new BigDecimal("5.00"));
    }

    @Test
    void delegatesMaintenanceCleaningAndReportOperations() {
        when(service.maintenance(true)).thenReturn(Map.of("estado", "MANUTENCAO"));
        when(service.report(any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(Map.of("quantidadeVendida", 0));
        assertEquals("MANUTENCAO", asMap(controller.maintenance("Bearer token-teste", new MaintenanceRequest(true))).get("estado"));
        assertEquals("Limpeza registrada.", asMap(controller.clean("Bearer token-teste")).get("mensagem"));
        LocalDateTime start = LocalDateTime.of(2026, 12, 1, 0, 0);
        LocalDateTime end = start.plusDays(1);
        assertEquals(0, asMap(controller.report("Bearer token-teste", start, end)).get("quantidadeVendida"));
        verify(service).maintenance(true);
        verify(service).clean();
        verify(service).report(start, end);
    }
    @SuppressWarnings("unchecked")
    private Map<String, Object> asMap(Object value) {
        return (Map<String, Object>) value;
    }
}
