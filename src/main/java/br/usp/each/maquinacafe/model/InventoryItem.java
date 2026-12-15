package br.usp.each.maquinacafe.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "inventory")
public class InventoryItem {
    @Id
    @Enumerated(EnumType.STRING)
    private Ingredient ingredient;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private int capacity;

    @Column(nullable = false)
    private int lowThreshold;

    protected InventoryItem() {
    }

    public InventoryItem(Ingredient ingredient, int quantity, int capacity, int lowThreshold) {
        this.ingredient = ingredient;
        this.quantity = quantity;
        this.capacity = capacity;
        this.lowThreshold = lowThreshold;
    }

    public Ingredient getIngredient() {
        return ingredient;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getLowThreshold() {
        return lowThreshold;
    }

    public void remove(int amount) {
        if (amount < 0 || quantity < amount) {
            throw new IllegalArgumentException("Estoque insuficiente: " + ingredient);
        }
        quantity -= amount;
    }

    public void refill(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser positiva");
        }
        if (quantity + amount > capacity) {
            throw new IllegalArgumentException("Reabastecimento acima da capacidade");
        }
        quantity += amount;
    }

    public boolean isLow() {
        return quantity < lowThreshold;
    }
}
