package com.group8.food.service;

import com.group8.food.domain.Complaint;
import com.group8.food.domain.ComplaintException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ComplaintRepository {
    private final List<Complaint> items = new ArrayList<>();
    public void save(Complaint c) { items.add(c); }
    public Complaint find(int id) {
        return items.stream().filter(c -> c.getId() == id).findFirst()
                .orElseThrow(() -> new ComplaintException("Complaint not found"));
    }
    public Optional<Complaint> findByOrder(int orderId) {
        return items.stream().filter(c -> c.getOrder().getId() == orderId).findFirst();
    }
    public List<Complaint> all() { return List.copyOf(items); }
}
