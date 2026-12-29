package com.codewithmosh.store.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class LoginRequest {
    @NotBlank(message = "username cannot be blank")
    @Email
    private String email;

    @NotBlank(message = "password cannot be blank")
    @Length(min = 6, max = 20)
    private String password;
}
