package com.codewithmosh.store.dtos;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class OrderDto {
    //id, status, createdAt, items []

    private final Long id;
    private final String status;
    private final LocalDateTime createdAt;
    private final List<OrderItemDto> items = new ArrayList<>();
    private final BigDecimal totalPrice;
}
