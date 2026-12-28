package com.group8.food;

import static org.junit.jupiter.api.Assertions.*;

import com.group8.food.domain.*;
import com.group8.food.notify.ComplaintEvents;
import com.group8.food.service.*;
import java.time.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class FoodDeliveryTest {
    final Instant now = Instant.parse("2026-12-27T12:00:00Z");
    final Clock clock = Clock.fixed(now, ZoneOffset.UTC);
    boolean gatewayWorks = true;
    final ComplaintEvents events = new ComplaintEvents();
    final ComplaintService complaints =
            new ComplaintService(new ComplaintRepository(), a -> gatewayWorks, events, clock);
    final DealService deals = new DealService(new DealRepository(), new PercentageDiscount(), clock);

    Order order(Duration ago) { return new Order(101, 850, OrderStatus.DELIVERED, now.minus(ago)); }
    Complaint open() { return complaints.file(order(Duration.ofHours(2)), Category.LATE, "Late"); }
    Instant days(int n) { return now.plus(Duration.ofDays(n)); }

    @Test void ut01_complaintIsOpened() { assertEquals("Open", open().status()); }

    @Test void ut02_complaintAtExactly24HoursIsAccepted() {
        assertNotNull(complaints.file(order(Duration.ofHours(24)), Category.LATE, "Late"));
    }
    @Test void ut03_complaintAfter24HoursIsRefused() {
        Order o = order(Duration.ofHours(24).plusSeconds(1));
        assertThrows(ComplaintException.class, () -> complaints.file(o, Category.LATE, "Late"));
    }
    @Test void ut04_secondComplaintIsRefused() {
        open();
        assertThrows(ComplaintException.class, () -> open());
    }
    @Test void ut05_blankDescriptionIsRefused() {
        Order o = order(Duration.ofHours(1));
        assertThrows(ComplaintException.class, () -> complaints.file(o, Category.LATE, "  "));
    }
    @Test void ut06_fullRefundIsAllowed() {
        assertEquals("Resolved", complaints.approveRefund(open().getId(), 850).status());
    }
    @Test void ut07_refundAbovePaidIsRefused() {
        int id = open().getId();
        assertThrows(ComplaintException.class, () -> complaints.approveRefund(id, 851));
    }
    @Test void ut08_failedRefundIsPendingThenRetried() {
        int id = open().getId();
        gatewayWorks = false;
        assertEquals("Refund Pending", complaints.approveRefund(id, 100).status());
        gatewayWorks = true;
        assertEquals("Resolved", complaints.retryRefund(id).status());
    }
    @Test void ut09_complaintIsNotRefundedTwice() {
        int id = open().getId();
        complaints.approveRefund(id, 100);
        assertThrows(ComplaintException.class, () -> complaints.approveRefund(id, 100));
    }
    @Test void ut10_rejectionNeedsReason() {
        int id = open().getId();
        assertThrows(ComplaintException.class, () -> complaints.reject(id, ""));
        assertEquals("Rejected", complaints.reject(id, "No proof").status());
    }
    @Test void ut11_percentBoundaries() {
        assertNotNull(deals.create("Low", 5, now, days(1)));
        assertNotNull(deals.create("High", 50, now, days(1)));
        assertThrows(IllegalArgumentException.class, () -> deals.create("x", 4, now, days(1)));
        assertThrows(IllegalArgumentException.class, () -> deals.create("x", 51, now, days(1)));
    }
    @Test void ut12_dealLongerThan30DaysIsRefused() {
        assertNotNull(deals.create("Month", 10, now, days(30)));
        assertThrows(IllegalArgumentException.class, () -> deals.create("Long", 10, now, days(31)));
    }
    @Test void ut13_bestDealIsAppliedOnce() {
        deals.create("Small", 10, now, days(1));
        deals.create("Big", 30, now, days(1));
        assertEquals(945, deals.applyBestDeal(1350));
    }
    @Test void ut14_discountIsCappedAt500() {
        deals.create("Half", 50, now, days(1));
        assertEquals(1500, deals.applyBestDeal(2000));
    }
    @Test void ut15_futureAndDeactivatedDealsAreIgnored() {
        deals.create("Later", 20, days(1), days(2));
        deals.create("Old", 20, days(-3), days(-1));
        deals.deactivate(deals.create("Off", 20, now, days(1)).getId());
        assertEquals(1000, deals.applyBestDeal(1000));
    }
    @Test void it01_orderWithDealThenComplaintAndRefund() {
        List<String> notices = new ArrayList<>();
        events.subscribe(c -> notices.add(c.status()));
        deals.create("Eid", 30, now, days(7));
        int paid = deals.applyBestDeal(1350);
        Order o = new Order(102, paid, OrderStatus.DELIVERED, now);
        Complaint c = complaints.file(o, Category.MISSING_ITEM, "Drink missing");
        complaints.approveRefund(c.getId(), paid);
        assertEquals(List.of("Open", "Resolved"), notices);
    }
}
