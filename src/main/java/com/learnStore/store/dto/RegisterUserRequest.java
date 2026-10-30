package com.learnStore.store.dto;

import com.learnStore.store.validation.Lowercase;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterUserRequest {
    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name must be less than 255 characters")
    String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Lowercase(message = "Email must be lowercase")
    String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 25, message = "Password must between 6 to 25 characters long")
    String password;
}
