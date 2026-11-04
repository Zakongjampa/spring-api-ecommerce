package com.learnStore.store.services;

import com.learnStore.store.entities.Order;
import com.learnStore.store.exceptions.OrderNotFoundException;
import com.learnStore.store.exceptions.ProductNotFoundException;
import com.learnStore.store.repositories.OrderRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;
import java.util.List;

@AllArgsConstructor
@Service
public class OrderService {
    private final AuthService authService;
    private final OrderRepository orderRepository;

    public List<Order> getAllOrders(){
        var user = authService.getCurrentUser();
        return orderRepository.getOrdersByCustomer(user);
    }

    public Order getOrder(Long orderId) throws AccessDeniedException {
        var order= orderRepository
                .getOrderWithItems(orderId)
                .orElseThrow(OrderNotFoundException::new);

        var user = authService.getCurrentUser();
        if(!order.isPlacedBy(user)){
            throw new AccessDeniedException("You don't have access to this order");
        }
        return order;
    }
}
