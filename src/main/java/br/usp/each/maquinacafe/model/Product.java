package br.usp.each.maquinacafe.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {
    @Id
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private int waterMl;

    @Column(nullable = false)
    private int coffeeG;

    @Column(nullable = false)
    private int milkMl;

    @Column(nullable = false)
    private int chocolateG;

    @Column(nullable = false)
    private int preparationSeconds;

    protected Product() {
    }

    public Product(
            Long id,
            String name,
            BigDecimal price,
            int waterMl,
            int coffeeG,
            int milkMl,
            int chocolateG,
            int preparationSeconds) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.waterMl = waterMl;
        this.coffeeG = coffeeG;
        this.milkMl = milkMl;
        this.chocolateG = chocolateG;
        this.preparationSeconds = preparationSeconds;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getWaterMl() {
        return waterMl;
    }

    public int getCoffeeG() {
        return coffeeG;
    }

    public int getMilkMl() {
        return milkMl;
    }

    public int getChocolateG() {
        return chocolateG;
    }

    public int getPreparationSeconds() {
        return preparationSeconds;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
