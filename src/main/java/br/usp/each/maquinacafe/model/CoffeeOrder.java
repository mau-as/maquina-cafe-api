package br.usp.each.maquinacafe.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name="coffee_orders")
public class CoffeeOrder {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) private Product product;
    @Column(nullable=false) private int sugarPortions;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private OrderStatus status;
    @Column(nullable=false,precision=8,scale=2) private BigDecimal chargedPrice;
    @Column(nullable=false) private LocalDateTime createdAt;
    @Column(nullable=false) private LocalDateTime expectedFinish;
    private LocalDateTime finishedAt;
    protected CoffeeOrder() {}
    public CoffeeOrder(Product product,int sugarPortions,BigDecimal price,LocalDateTime now){this.product=product;this.sugarPortions=sugarPortions;this.chargedPrice=price;this.createdAt=now;this.expectedFinish=now.plusSeconds(product.getPreparationSeconds());this.status=OrderStatus.EM_PREPARO;}
    public Long getId(){return id;} public Product getProduct(){return product;} public int getSugarPortions(){return sugarPortions;} public OrderStatus getStatus(){return status;} public BigDecimal getChargedPrice(){return chargedPrice;} public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getExpectedFinish(){return expectedFinish;} public LocalDateTime getFinishedAt(){return finishedAt;}
    public boolean isExpired(LocalDateTime now){return status==OrderStatus.EM_PREPARO&&!now.isBefore(expectedFinish);}
    public void complete(LocalDateTime now){status=OrderStatus.CONCLUIDO;finishedAt=now;}
    public void cancel(){status=OrderStatus.CANCELADO;}
}
