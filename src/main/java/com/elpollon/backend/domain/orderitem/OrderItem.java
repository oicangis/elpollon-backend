package com.elpollon.backend.domain.orderitem;

import com.elpollon.backend.domain.order.Order;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // Se guarda el nombre como snapshot: si el producto se borra o cambia
    // de nombre/precio, el historial de la orden no debe verse afectado.
    @Column(name = "product_name", nullable = false, length = 150)
    private String productName;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    protected OrderItem() {}

    public OrderItem(Order order, String productName, BigDecimal unitPrice, Integer quantity) {
        this.order = order;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    // Getters (unitPrice y productName son inmutables por diseño: sin setters)
    public Long getId() { return id; }
    public Order getOrder() { return order; }
    public String getProductName() { return productName; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}