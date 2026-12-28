package com.group8.food.service;

public interface DiscountStrategy {
    int discount(int subtotal, int percent);
}
