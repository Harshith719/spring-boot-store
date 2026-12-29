package com.codewithmosh.store.services;

import com.codewithmosh.store.dtos.PaymentResult;
import com.codewithmosh.store.dtos.PaymentSession;
import com.codewithmosh.store.entities.Order;

public interface PaymentGateway {
    //checkout should create the order in the gateway server and return session to the client
    PaymentSession checkout(Order order);

    //webhook should verify signature and update order status in the DB
    PaymentResult parseWebhook(String payload, String signature);

    //verify from browser with via the verify endpoint
    boolean verify(String providerOrderId, String paymentId, String signature);
}
