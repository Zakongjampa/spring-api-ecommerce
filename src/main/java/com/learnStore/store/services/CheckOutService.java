package com.learnStore.store.services;

import com.learnStore.store.dto.CheckOutRequest;
import com.learnStore.store.dto.CheckOutResponse;
import com.learnStore.store.entities.Order;
import com.learnStore.store.exceptions.CartEmptyException;
import com.learnStore.store.exceptions.CartNotFoundException;
import com.learnStore.store.exceptions.PaymentException;
import com.learnStore.store.repositories.CartRepository;
import com.learnStore.store.repositories.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@RequiredArgsConstructor
@Service
public class CheckOutService {
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;

    private final AuthService authService;
    private final CartService cartService;
    private final PaymentGateway paymentGateway;

    @Value("${websiteUrl}")
    private String websiteUrl;

    @Transactional
    public CheckOutResponse checkout(CheckOutRequest request)  {
        var cart =cartRepository.getCartWithItems(request.getCartId()).orElse(null);

        if(cart ==  null){
            throw new CartNotFoundException();
        }

        if(cart.isEmpty())
            throw  new CartEmptyException();


        // map cart to order
        var order = Order.fromCart(cart,authService.getCurrentUser());
        orderRepository.save(order);

        // create a checkout session
        try {
            var session =paymentGateway.createCheckoutSession(order);
            cartService.removeAllItems(request.getCartId());
            return new CheckOutResponse(order.getId(), session.getCheckoutUrl());
        }catch (PaymentException ex){
            orderRepository.delete(order);
            throw ex;
        }
    }

    public void handleWebhookEvent(WebhookRequest request){
         paymentGateway.parseWebhookRequest(request)
                 .ifPresent(paymentResult ->{
                             var order = orderRepository.findById(paymentResult.getOrderId()).orElseThrow();
                             order.setStatus(paymentResult.getPaymentStatus());
                             orderRepository.save(order);
                         });

    }
}
