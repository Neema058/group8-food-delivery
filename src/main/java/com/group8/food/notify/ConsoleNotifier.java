package com.group8.food.notify;

import com.group8.food.domain.Complaint;

public class ConsoleNotifier implements ComplaintListener {
    public void onStatusChanged(Complaint c) {
        System.out.println("Customer notified: complaint " + c.getId() + " is " + c.status());
    }
}
