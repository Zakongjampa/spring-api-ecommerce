package com.learnStore.store.controllers;

import com.learnStore.store.dto.*;
import com.learnStore.store.dto.AddItemToCartRequest;
import com.learnStore.store.dto.CartDto;
import com.learnStore.store.dto.CartItemDto;
import com.learnStore.store.dto.UpdateCartRequestItem;
import com.learnStore.store.exceptions.CartNotFoundException;
import com.learnStore.store.exceptions.ProductNotFoundException;
import com.learnStore.store.mappers.CartMapper;
import com.learnStore.store.services.CartService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.*;

@AllArgsConstructor
@RestController
@RequestMapping("/carts")
public class CartController {

    private final CartMapper cartMapper;
    CartService cartService;

    @PostMapping
    public ResponseEntity<CartDto> createCart(
            UriComponentsBuilder uriComponentsBuilder
    ){
       var cartDto = cartService.createCart();
        var uri = uriComponentsBuilder.path("/carts/{id}").buildAndExpand(cartDto.getId()).toUri();
        return ResponseEntity.created(uri).body(cartDto);
    }


    @PostMapping("/{cartId}/items")
    public ResponseEntity<CartDto> addToCart(
            @Valid @PathVariable(name = "cartId")UUID id,
            @RequestBody AddItemToCartRequest addItemToCartRequest,
            UriComponentsBuilder uriBuilder) {
        var cart = cartService.addToCart(id,addItemToCartRequest);
        var uri = uriBuilder.path("/carts/{id}").buildAndExpand(cart.getId()).toUri();
        return ResponseEntity.created(uri).body(cartMapper.toDto(cart));
    }


    @GetMapping("/{cartId}")
    public ResponseEntity<CartDto> getCart(
            @PathVariable(name = "cartId") UUID uuid
    ){
        var cartDto = cartService.getCart(uuid);
        return ResponseEntity.ok(cartDto);


    }

    @PutMapping("/{cartId}/items/{productId}")
    public ResponseEntity<CartItemDto> updateCartItem(
            @PathVariable(name = "cartId") UUID cartId,
            @PathVariable(name = "productId") Long productId,
            @Valid @RequestBody UpdateCartRequestItem request
    ){
       var cartItem = cartService.updateCartItem(cartId,productId,request);
        return ResponseEntity.ok(cartItem);

    }


    @DeleteMapping("/{cartId}/items/{productId}")
    public ResponseEntity<?> removeProduct(
            @PathVariable(name = "cartId") UUID cartId,
            @PathVariable(name = "productId") Long productId

    ){
        cartService.removeItem(cartId,productId);
        return ResponseEntity.noContent().build();

    }

    @DeleteMapping("/{cartId}/items")
    public ResponseEntity<?> removeAllProducts(
            @PathVariable(name = "cartId") UUID cartId
    ){
        cartService.removeAllItems(cartId);
        return ResponseEntity.noContent().build();

    }


    @GetMapping
    public ResponseEntity<List<CartDto>> getAllCarts(){
        return ResponseEntity.ok(cartService.showAllItems());
    }

    @ExceptionHandler(CartNotFoundException.class)
    public ResponseEntity<Map<String,String>> handleCartNotFound(){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                Map.of("error", "Cart not found.")
        );
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<Map<String,String>> handleProductNotFound(){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                Map.of("error", "Product Not found in the given cart")
        );
    }
}
