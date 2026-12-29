package com.codewithmosh.store.dtos;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Map;

@RequiredArgsConstructor
@Getter
public class PaymentSession {
    private final String providerOrderId;
    private final Long amount;
    private final String currency;
    private final Map<String, String> clientData;
}
