package com.codewithmosh.store.exceptions;

import com.razorpay.RazorpayException;

public class PaymentException extends RuntimeException {
    public PaymentException(RazorpayException e) {
        super(e.getMessage());
    }

    public PaymentException(String message, Throwable cause) {
        super(message, cause);
    }

    public PaymentException(String message) {
        super(message);
    }
}
