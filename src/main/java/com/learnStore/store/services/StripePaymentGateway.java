package com.learnStore.store.services;

import com.learnStore.store.entities.Order;
import com.learnStore.store.entities.OrderItem;
import com.learnStore.store.entities.PaymentStatus;
import com.learnStore.store.exceptions.PaymentException;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class StripePaymentGateway implements PaymentGateway{
    @Value("${websiteUrl}")
    private String websiteUrl;

    @Value("${stripe.webhookSecretKey}")
    private String webhookSecretKey;

    @Override
    public CheckoutSession createCheckoutSession(Order order) {
        try {
            var builder = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setSuccessUrl(websiteUrl+ "/checkout-success?orderId="+order.getId())
                    .setCancelUrl(websiteUrl+ "/checkout-cancel")
                    .putMetadata("order_id", order.getId().toString());

            order.getItems().forEach(item -> {
                var lineItem = createLineItem(item);
                builder.addLineItem(lineItem);
            });

            var session = Session.create(builder.build());
            return new CheckoutSession(session.getUrl());
        }catch (StripeException ex){
            System.out.println(ex.getMessage());
            throw new PaymentException();
        }

    }

    @Override
    public Optional<PaymentResult> parseWebhookRequest(WebhookRequest request) {
        var signature = request.getHeaders().get("stripe-signature");
        if (signature == null) {
            signature = request.getHeaders().get("Stripe-Signature");
        }

        try {
            var event =  Webhook.constructEvent(request.getPayload(), signature, webhookSecretKey);


            return switch (event.getType()) {
                case "checkout.session.completed" -> {
                    Session session = extractSession(event);
                    // Check if payment was successful
                    if ("paid".equals(session.getPaymentStatus())) {
                        yield Optional.of(new PaymentResult(extractOrderIdFromSession(session), PaymentStatus.PAID));
                    }
                    yield Optional.empty();
                }
                case "checkout.session.async_payment_failed" -> {
                    Session session = extractSession(event);
                    yield Optional.of(new PaymentResult(extractOrderIdFromSession(session), PaymentStatus.FAILED));
                }
                default -> Optional.empty();
            };
        } catch (SignatureVerificationException e) {
            throw new PaymentException("Invalid Signature");
        }

    }

    private Session extractSession(Event event) {
        var stripeObject = event.getDataObjectDeserializer().getObject().orElseThrow(
                () -> new PaymentException("Could not deserialize Stripe event. Check the SDK and API version"));

        if (!(stripeObject instanceof Session)) {
            throw new PaymentException("Expected a Checkout Session object");
        }
        return (Session) stripeObject;
    }

    private Long extractOrderIdFromSession(Session session) {
        var metadata = session.getMetadata();
        if (metadata == null || !metadata.containsKey("order_id")) {
            throw new PaymentException("Missing order_id in Stripe session metadata");
        }
        return Long.valueOf(metadata.get("order_id"));
    }

    private SessionCreateParams.LineItem createLineItem(OrderItem item) {
        return SessionCreateParams.LineItem.builder()
                .setQuantity(Long.valueOf(item.getQuantity()))
                .setPriceData(
                        createPriceData(item)
                ).build();
    }

    private SessionCreateParams.LineItem.PriceData createPriceData(OrderItem item) {
        return SessionCreateParams.LineItem.PriceData.builder()
                .setCurrency("eur")
                .setUnitAmountDecimal(
                    item.getUnitPrice().multiply(BigDecimal.valueOf(100)))
                .setProductData(createProduct(item)).build();
    }

    private SessionCreateParams.LineItem.PriceData.ProductData createProduct(OrderItem item) {
        return SessionCreateParams.LineItem.PriceData.ProductData.builder()
                .setName(item.getProduct().getName())
                .build();
    }
}
