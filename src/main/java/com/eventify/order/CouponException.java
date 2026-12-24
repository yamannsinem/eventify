package com.eventify.order;

public class CouponException extends RuntimeException {

    private final String field;

    public CouponException(String message) {
        this(null, message);
    }

    public CouponException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
