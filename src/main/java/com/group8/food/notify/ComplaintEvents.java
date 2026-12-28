package com.group8.food.notify;

import com.group8.food.domain.Complaint;
import java.util.ArrayList;
import java.util.List;

public class ComplaintEvents {
    private final List<ComplaintListener> listeners = new ArrayList<>();
    public void subscribe(ComplaintListener l) { listeners.add(l); }
    public void publish(Complaint c) { listeners.forEach(l -> l.onStatusChanged(c)); }
}
