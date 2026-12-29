package com.codewithmosh.store.dtos;

import com.codewithmosh.store.entities.PaymentStatus;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class PaymentResult {
    private final PaymentStatus status;
    private final String providerOrderId;
}
