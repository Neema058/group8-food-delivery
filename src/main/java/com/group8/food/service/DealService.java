package com.group8.food.service;

import com.group8.food.domain.Deal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;

public class DealService {
    private final DealRepository repository;
    private final DiscountStrategy strategy;
    private final Clock clock;

    public DealService(DealRepository repository, DiscountStrategy strategy, Clock clock) {
        this.repository = repository;
        this.strategy = strategy;
        this.clock = clock;
    }
    public Deal create(String title, int percent, Instant start, Instant end) {
        Deal d = new Deal(repository.all().size() + 1, title, percent, start, end);
        repository.save(d);
        return d;
    }
    public void update(int id, String title, int percent) { repository.find(id).change(title, percent); }
    public void deactivate(int id) { repository.find(id).deactivate(); }
    public List<Deal> activeDeals() {
        return repository.all().stream().filter(d -> d.isActiveAt(clock.instant())).toList();
    }
    public int applyBestDeal(int subtotal) {
        int best = activeDeals().stream()
                .mapToInt(d -> strategy.discount(subtotal, d.getPercent())).max().orElse(0);
        return subtotal - best;
    }
}
