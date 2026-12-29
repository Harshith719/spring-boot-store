package com.codewithmosh.store.dtos;

import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Data
@RequiredArgsConstructor
public class CheckoutResponse {
    private final Long orderId;
    private final String keyId;
    private final String razorpayOrderId;
    private final BigDecimal totalPrice;
    private final String currency;

}
