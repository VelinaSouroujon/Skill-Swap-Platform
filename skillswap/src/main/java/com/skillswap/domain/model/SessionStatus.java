package com.skillswap.domain.model;

public enum SessionStatus {
    PENDING,    // Request sent, credits held
    CONFIRMED,  // Teacher accepted
    REJECTED,   // Teacher declined (credits refunded)
    COMPLETED,  // Session finished
    CANCELLED   // User cancelled (credits refunded if >24h)
}