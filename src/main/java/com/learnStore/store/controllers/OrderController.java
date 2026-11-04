package com.learnStore.store.controllers;

import com.learnStore.store.dto.ErrorDto;
import com.learnStore.store.dto.OrderDto;
import com.learnStore.store.exceptions.OrderNotFoundException;
import com.learnStore.store.mappers.OrderMapper;
import com.learnStore.store.repositories.OrderRepository;
import com.learnStore.store.services.OrderService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orderService;
    private final OrderMapper orderMapper;
    private final OrderRepository orderRepository;

    @GetMapping
    public List<OrderDto> getOrders(){
       var orders = orderService.getAllOrders();
        return orders.stream().map(orderMapper::toDto).toList();
    }

    @GetMapping("/{orderId}")
    public OrderDto getOrder(@PathVariable(name = "orderId") Long orderId) throws AccessDeniedException {
        var order = orderService.getOrder(orderId);
        return orderMapper.toDto(order);
    }


    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<Void> handleOrderNotFoundException(){
        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorDto> handleAccessDeniedException(Exception e){
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(new ErrorDto(e.getMessage()) );
    }

}
