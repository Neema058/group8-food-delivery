package com.group8.food.app;

import com.group8.food.domain.*;
import com.group8.food.service.*;
import java.time.Instant;

public class FoodDeliveryFacade {
    private final ComplaintService complaints;
    private final DealService deals;

    public FoodDeliveryFacade(ComplaintService complaints, DealService deals) {
        this.complaints = complaints;
        this.deals = deals;
    }
    public Complaint fileComplaint(Order o, Category c, String text) { return complaints.file(o, c, text); }
    public Complaint approveRefund(int id, int amount) { return complaints.approveRefund(id, amount); }
    public Deal createDeal(String title, int percent, Instant start, Instant end) {
        return deals.create(title, percent, start, end);
    }
    public int applyBestDeal(int subtotal) { return deals.applyBestDeal(subtotal); }
}
