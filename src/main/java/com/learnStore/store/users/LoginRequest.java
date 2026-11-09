package com.learnStore.store.users;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "Email is required")
    @Email(message = "Give correct Email format")
    private String email;
    @NotBlank(message = "Password is required")
    private String password;
}
