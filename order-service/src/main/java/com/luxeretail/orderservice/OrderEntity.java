package com.luxeretail.orderservice;

import jakarta.persistence.*;

@Entity
@Table(name = "customer_orders")
public class OrderEntity {

    @Id
    private String orderId;

    @Column(nullable = false)
    private String itemId;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private String status;

    public OrderEntity() {
    }

    public OrderEntity(String orderId, String itemId,
                       int quantity, String status) {
        this.orderId = orderId;
        this.itemId = itemId;
        this.quantity = quantity;
        this.status = status;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getItemId() {
        return itemId;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getStatus() {
        return status;
    }

    public void markAsPaid() {
        this.status = "PAID";
    }
}
