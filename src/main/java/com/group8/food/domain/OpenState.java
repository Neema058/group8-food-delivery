package com.group8.food.domain;

class OpenState implements ComplaintState {
    public void resolve(Complaint c) { c.setState(new ResolvedState()); }
    public void reject(Complaint c, String reason) {
        c.setNote(reason);
        c.setState(new RejectedState());
    }
    public void markRefundPending(Complaint c) { c.setState(new RefundPendingState()); }
    public String name() { return "Open"; }
}
