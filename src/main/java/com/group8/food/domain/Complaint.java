package com.group8.food.domain;

public class Complaint {
    private final int id;
    private final Order order;
    private final Category category;
    private final String description;
    private String note = "";
    private int refundAmount;
    private ComplaintState state = new OpenState();

    public Complaint(int id, Order order, Category category, String description) {
        this.id = id;
        this.order = order;
        this.category = category;
        this.description = description;
    }
    public void resolve() { state.resolve(this); }
    public void reject(String reason) { state.reject(this, reason); }
    public void markRefundPending() { state.markRefundPending(this); }
    public String status() { return state.name(); }

    public int getId() { return id; }
    public Order getOrder() { return order; }
    public Category getCategory() { return category; }
    public String getDescription() { return description; }
    public String getNote() { return note; }
    public int getRefundAmount() { return refundAmount; }
    public void setRefundAmount(int amount) { refundAmount = amount; }
    void setNote(String text) { note = text; }
    void setState(ComplaintState next) { state = next; }
}
