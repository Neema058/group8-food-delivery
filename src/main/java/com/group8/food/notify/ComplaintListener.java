package com.group8.food.notify;

import com.group8.food.domain.Complaint;

public interface ComplaintListener {
    void onStatusChanged(Complaint c);
}
