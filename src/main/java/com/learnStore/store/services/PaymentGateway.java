package com.learnStore.store.services;

import com.learnStore.store.entities.Order;
import com.learnStore.store.entities.PaymentStatus;

import java.util.Optional;

public interface PaymentGateway {
    CheckoutSession createCheckoutSession(Order order);

    Optional<PaymentResult> parseWebhookRequest(WebhookRequest request);
}
