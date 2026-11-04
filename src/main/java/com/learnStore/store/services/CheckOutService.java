package com.learnStore.store.services;

import com.learnStore.store.dto.CheckOutRequest;
import com.learnStore.store.dto.CheckOutResponse;
import com.learnStore.store.dto.ErrorDto;
import com.learnStore.store.entities.Order;
import com.learnStore.store.exceptions.CartEmptyException;
import com.learnStore.store.exceptions.CartNotFoundException;
import com.learnStore.store.repositories.CartRepository;
import com.learnStore.store.repositories.OrderRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class CheckOutService {
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;

    private final AuthService authService;
    private final CartService cartService;

    public CheckOutResponse checkout(CheckOutRequest request){
        var cart =cartRepository.getCartWithItems(request.getCartId()).orElse(null);

        if(cart ==  null){
            throw new CartNotFoundException();
        }

        if(cart.isEmpty())
            throw  new CartEmptyException();


        // map cart to order
        var order = Order.fromCart(cart,authService.getCurrentUser());
        orderRepository.save(order);
        cartService.removeAllItems(request.getCartId());
        return new CheckOutResponse(order.getId());
    }
}
