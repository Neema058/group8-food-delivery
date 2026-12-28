package com.group8.food.domain;

public interface ComplaintState {
    default void resolve(Complaint c) { throw new ComplaintException("Cannot resolve: " + name()); }
    default void reject(Complaint c, String reason) { throw new ComplaintException("Cannot reject: " + name()); }
    default void markRefundPending(Complaint c) { throw new ComplaintException("Cannot change: " + name()); }
    String name();
}
