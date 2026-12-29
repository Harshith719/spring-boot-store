package com.codewithmosh.store.dtos;

import lombok.Getter;

@Getter
public class AddItemToCartRequest {
    private Long productId;
    private Integer quantity;
}
