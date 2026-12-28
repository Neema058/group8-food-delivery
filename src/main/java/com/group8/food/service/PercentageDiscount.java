package com.group8.food.service;

public class PercentageDiscount implements DiscountStrategy {
    public static final int MAX_DISCOUNT = 500;
    public int discount(int subtotal, int percent) {
        return Math.min(MAX_DISCOUNT, subtotal * percent / 100);
    }
}
