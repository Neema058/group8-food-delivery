package com.group8.food.service;

import com.group8.food.domain.*;
import com.group8.food.notify.ComplaintEvents;
import com.group8.food.payment.PaymentGateway;
import java.time.Clock;
import java.time.Duration;
import java.util.List;

public class ComplaintService {
    private final ComplaintRepository repository;
    private final PaymentGateway gateway;
    private final ComplaintEvents events;
    private final Clock clock;

    public ComplaintService(ComplaintRepository repository, PaymentGateway gateway,
                            ComplaintEvents events, Clock clock) {
        this.repository = repository;
        this.gateway = gateway;
        this.events = events;
        this.clock = clock;
    }
    public Complaint file(Order o, Category category, String text) {
        if (!o.isDelivered()) throw new ComplaintException("Order is not delivered");
        if (Duration.between(o.getDeliveredAt(), clock.instant()).compareTo(Duration.ofHours(24)) > 0)
            throw new ComplaintException("The 24 hour limit has passed");
        if (repository.findByOrder(o.getId()).isPresent())
            throw new ComplaintException("This order already has a complaint");
        if (category == null || text == null || text.isBlank())
            throw new ComplaintException("Category and description are required");
        Complaint c = new Complaint(repository.all().size() + 1, o, category, text);
        repository.save(c);
        events.publish(c);
        return c;
    }
    public Complaint approveRefund(int id, int amount) {
        Complaint c = repository.find(id);
        if (!c.status().equals("Open")) throw new ComplaintException("Complaint is not open");
        if (amount <= 0 || amount > c.getOrder().getPaidAmount())
            throw new ComplaintException("Refund must be between 1 and the amount paid");
        c.setRefundAmount(amount);
        if (gateway.refund(amount)) c.resolve();
        else c.markRefundPending();
        events.publish(c);
        return c;
    }
    public Complaint retryRefund(int id) {
        Complaint c = repository.find(id);
        if (!c.status().equals("Refund Pending")) throw new ComplaintException("No refund is pending");
        if (gateway.refund(c.getRefundAmount())) {
            c.resolve();
            events.publish(c);
        }
        return c;
    }
    public Complaint reject(int id, String reason) {
        if (reason == null || reason.isBlank()) throw new ComplaintException("A reason is required");
        Complaint c = repository.find(id);
        c.reject(reason);
        events.publish(c);
        return c;
    }
    public List<Complaint> findByStatus(String status) {
        return repository.all().stream().filter(c -> c.status().equals(status)).toList();
    }
}
