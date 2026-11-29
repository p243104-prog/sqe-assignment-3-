package com.voyara.travel.entity;

/**
 * Full booking lifecycle (8 statuses).
 * Typical flow: PENDING -> AWAITING_PAYMENT -> PAYMENT_SUBMITTED -> CONFIRMED -> COMPLETED
 * Exceptional: CANCELLED, REJECTED (payment verification failed), REFUNDED.
 */
public enum BookingStatus {
    PENDING,
    AWAITING_PAYMENT,
    PAYMENT_SUBMITTED,
    CONFIRMED,
    COMPLETED,
    CANCELLED,
    REJECTED,
    REFUNDED
}
