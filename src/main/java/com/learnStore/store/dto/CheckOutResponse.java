package com.learnStore.store.dto;

import lombok.Data;

@Data
public class CheckOutResponse {
    private  Long orderId;

    public CheckOutResponse(Long id) {
        orderId = id;
    }
}
