package br.usp.each.maquinacafe.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class CoffeeOrderTest {
    @Test
    void startsInPreparationAndExpiresAtExpectedFinish() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 14, 10, 0);
        Product product = new Product(1L, "Expresso", new BigDecimal("4.00"), 40, 8, 0, 0, 5);
        CoffeeOrder order = new CoffeeOrder(product, 1, product.getPrice(), start);
        assertEquals(OrderStatus.EM_PREPARO, order.getStatus());
        assertFalse(order.isExpired(start.plusSeconds(4)));
        assertTrue(order.isExpired(start.plusSeconds(5)));
    }

    @Test
    void completesOrderAndRecordsFinishTime() {
        LocalDateTime now = LocalDateTime.now();
        Product product = new Product(1L, "Expresso", new BigDecimal("4.00"), 40, 8, 0, 0, 5);
        CoffeeOrder order = new CoffeeOrder(product, 0, product.getPrice(), now);
        order.complete(now.plusSeconds(5));
        assertEquals(OrderStatus.CONCLUIDO, order.getStatus());
        assertEquals(now.plusSeconds(5), order.getFinishedAt());
    }

    @Test
    void cancelsOrder() {
        Product product = new Product(1L, "Expresso", new BigDecimal("4.00"), 40, 8, 0, 0, 5);
        CoffeeOrder order = new CoffeeOrder(product, 0, product.getPrice(), LocalDateTime.now());
        order.cancel();
        assertEquals(OrderStatus.CANCELADO, order.getStatus());
    }
}
