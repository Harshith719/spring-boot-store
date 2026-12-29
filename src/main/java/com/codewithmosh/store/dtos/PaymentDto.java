package com.codewithmosh.store.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class PaymentDto {
//    razorpay_order_id: resp.razorpay_order_id,
//    razorpay_payment_id: resp.razorpay_payment_id,
//    razorpay_signature: resp.razorpay_signature
    @JsonProperty("order_id")
    @NotNull
    private final Long orderId;

    @JsonProperty("razorpay_payment_id")
    @NotBlank
    private final String razorpayPaymentId;

    @JsonProperty("razorpay_signature")
    @NotBlank
    private final String razorpaySignature;
}
