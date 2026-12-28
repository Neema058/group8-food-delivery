package com.group8.food.domain;

import java.time.Duration;
import java.time.Instant;

public class Deal {
    private final int id;
    private String title;
    private int percent;
    private final Instant start;
    private final Instant end;
    private boolean active = true;

    public Deal(int id, String title, int percent, Instant start, Instant end) {
        if (!end.isAfter(start) || Duration.between(start, end).compareTo(Duration.ofDays(30)) > 0) {
            throw new IllegalArgumentException("A deal can run for at most 30 days");
        }
        this.id = id;
        this.start = start;
        this.end = end;
        change(title, percent);
    }
    public void change(String newTitle, int newPercent) {
        if (newTitle == null || newTitle.isBlank()) throw new IllegalArgumentException("Title is required");
        if (newPercent < 5 || newPercent > 50) throw new IllegalArgumentException("Discount must be 5% to 50%");
        title = newTitle;
        percent = newPercent;
    }
    public boolean isActiveAt(Instant t) { return active && !t.isBefore(start) && !t.isAfter(end); }
    public void deactivate() { active = false; }
    public int getId() { return id; }
    public String getTitle() { return title; }
    public int getPercent() { return percent; }
}
