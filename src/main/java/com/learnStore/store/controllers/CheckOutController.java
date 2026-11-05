package com.learnStore.store.controllers;

import com.learnStore.store.dto.CheckOutRequest;
import com.learnStore.store.dto.ErrorDto;
import com.learnStore.store.exceptions.CartEmptyException;
import com.learnStore.store.exceptions.CartNotFoundException;
import com.learnStore.store.exceptions.PaymentException;
import com.learnStore.store.repositories.OrderRepository;
import com.learnStore.store.services.CheckOutService;
import com.learnStore.store.services.WebhookRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@RequiredArgsConstructor
@RestController
@RequestMapping("/checkout")
public class CheckOutController {
    private final CheckOutService checkOutService;
    private final OrderRepository orderRepository;



    @PostMapping
    public ResponseEntity<?> checkOut( @Valid @RequestBody CheckOutRequest request ){
            return ResponseEntity.ok(checkOutService.checkout(request));
    }

    @PostMapping("/webhook")
    public void handleWebhook(
            @RequestHeader Map<String, String> headers,
            @RequestBody String payload
    ) {
        checkOutService.handleWebhookEvent(new WebhookRequest(headers, payload));
    }

    @ExceptionHandler(PaymentException.class)
    public ResponseEntity<?> handlePaymentException(){
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorDto("Error creating a checkout session"));
    }

    @ExceptionHandler({CartNotFoundException.class, CartEmptyException.class})
    public ResponseEntity<ErrorDto> handleException(Exception e){
        return ResponseEntity.badRequest().body(new ErrorDto(e.getMessage()));
    }

}
