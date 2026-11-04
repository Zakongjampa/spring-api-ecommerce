package com.learnStore.store.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class CheckOutRequest {
    @NotNull(message = "Card id is required.")
    private UUID cartId;
}
