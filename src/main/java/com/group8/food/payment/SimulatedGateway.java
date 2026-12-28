package com.group8.food.payment;

public class SimulatedGateway implements PaymentGateway {
    public boolean refund(int amount) { return amount > 0; }
}
