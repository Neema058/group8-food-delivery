package com.group8.food.domain;

class RefundPendingState implements ComplaintState {
    public void resolve(Complaint c) { c.setState(new ResolvedState()); }
    public String name() { return "Refund Pending"; }
}
