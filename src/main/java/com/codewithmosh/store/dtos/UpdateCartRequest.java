package com.codewithmosh.store.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateCartRequest {
    @NotNull
    @Min(value = 1, message = "quantity must be greater than or equal to 1")
    @Max(value = 100, message = "quantity must be less than or equal to 100")
    private Integer quantity;
}
