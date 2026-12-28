package com.group8.food.payment;

public interface PaymentGateway {
    boolean refund(int amount);
}
