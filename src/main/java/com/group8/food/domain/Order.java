package com.group8.food.domain;

import java.time.Instant;

public class Order {
    private final int id;
    private final int paidAmount;
    private final OrderStatus status;
    private final Instant deliveredAt;

    public Order(int id, int paidAmount, OrderStatus status, Instant deliveredAt) {
        this.id = id;
        this.paidAmount = paidAmount;
        this.status = status;
        this.deliveredAt = deliveredAt;
    }
    public int getId() { return id; }
    public int getPaidAmount() { return paidAmount; }
    public Instant getDeliveredAt() { return deliveredAt; }
    public boolean isDelivered() { return status == OrderStatus.DELIVERED && deliveredAt != null; }
}
