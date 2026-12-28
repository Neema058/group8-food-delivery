package com.group8.food.app;

import com.group8.food.domain.*;
import com.group8.food.notify.*;
import com.group8.food.payment.SimulatedGateway;
import com.group8.food.service.*;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

public class Main {
    public static void main(String[] args) {
        Clock clock = Clock.systemUTC();
        ComplaintEvents events = new ComplaintEvents();
        events.subscribe(new ConsoleNotifier());
        FoodDeliveryFacade app = new FoodDeliveryFacade(
                new ComplaintService(new ComplaintRepository(), new SimulatedGateway(), events, clock),
                new DealService(new DealRepository(), new PercentageDiscount(), clock));

        Instant now = clock.instant();
        app.createDeal("Eid Offer", 30, now, now.plus(Duration.ofDays(7)));
        System.out.println("Rs. 1350 after best deal: Rs. " + app.applyBestDeal(1350));

        Order order = new Order(101, 850, OrderStatus.DELIVERED, now.minus(Duration.ofHours(2)));
        Complaint c = app.fileComplaint(order, Category.LATE, "Food arrived very late");
        app.approveRefund(c.getId(), 400);
    }
}
