package com.codewithmosh.store.dtos;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@RequiredArgsConstructor
@Getter
public class ProductDto {
    private final Long id;
    private final String name;
    private final String description;
    private final BigDecimal price;
    private final Byte categoryId;
}
