package com.codewithmosh.store.dtos;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemDto {
    private final OrderProductDto product;
    private final Integer quantity;
    private final BigDecimal totalPrice;
}
