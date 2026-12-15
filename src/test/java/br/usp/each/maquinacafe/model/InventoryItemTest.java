package br.usp.each.maquinacafe.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class InventoryItemTest {
    @Test
    void removesIngredientFromStock() {
        InventoryItem item = new InventoryItem(Ingredient.AGUA, 100, 200, 40);
        item.remove(25);
        assertEquals(75, item.getQuantity());
    }

    @Test
    void refusesNegativeOrInsufficientRemoval() {
        InventoryItem item = new InventoryItem(Ingredient.CAFE, 10, 100, 20);
        assertThrows(IllegalArgumentException.class, () -> item.remove(-1));
        assertThrows(IllegalArgumentException.class, () -> item.remove(11));
        assertEquals(10, item.getQuantity());
    }

    @Test
    void refillsWithoutExceedingCapacity() {
        InventoryItem item = new InventoryItem(Ingredient.LEITE, 80, 100, 20);
        item.refill(20);
        assertEquals(100, item.getQuantity());
        assertThrows(IllegalArgumentException.class, () -> item.refill(1));
        assertThrows(IllegalArgumentException.class, () -> item.refill(0));
    }

    @Test
    void identifiesLowStockOnlyBelowThreshold() {
        InventoryItem item = new InventoryItem(Ingredient.COPOS, 10, 50, 10);
        assertFalse(item.isLow());
        item.remove(1);
        assertTrue(item.isLow());
    }
}
