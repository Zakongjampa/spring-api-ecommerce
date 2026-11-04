package com.learnStore.store.controllers;

import com.learnStore.store.dto.CheckOutRequest;
import com.learnStore.store.dto.CheckOutResponse;
import com.learnStore.store.dto.ErrorDto;
import com.learnStore.store.exceptions.CartEmptyException;
import com.learnStore.store.exceptions.CartNotFoundException;
import com.learnStore.store.services.CheckOutService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@AllArgsConstructor
@RestController
@RequestMapping("checkout")
public class CheckOutController {
    private final CheckOutService checkOutService;

    @PostMapping
    public CheckOutResponse checkOut( @Valid @RequestBody CheckOutRequest request ){
        return checkOutService.checkout(request);
    }

    @ExceptionHandler({CartNotFoundException.class, CartEmptyException.class})
    public ResponseEntity<ErrorDto> handleException(Exception e){
        return ResponseEntity.badRequest().body(new ErrorDto(e.getMessage()));
    }

}
