package com.group8.food.service;

import com.group8.food.domain.Deal;
import java.util.ArrayList;
import java.util.List;

public class DealRepository {
    private final List<Deal> items = new ArrayList<>();
    public void save(Deal d) { items.add(d); }
    public Deal find(int id) {
        return items.stream().filter(d -> d.getId() == id).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Deal not found"));
    }
    public List<Deal> all() { return List.copyOf(items); }
}
