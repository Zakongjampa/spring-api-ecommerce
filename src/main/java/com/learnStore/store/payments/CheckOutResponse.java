package com.learnStore.store.payments;

import lombok.Data;

@Data
public class CheckOutResponse {
    private  Long orderId;
    private String checkoutURL;

    public CheckOutResponse(Long id, String checkoutURL) {
        orderId = id;
        this.checkoutURL = checkoutURL;
    }
}
