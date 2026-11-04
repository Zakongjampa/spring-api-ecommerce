package com.learnStore.store.exceptions;

public class CartNotFoundException extends RuntimeException {
    public CartNotFoundException(){
        super("Cart is empty!");
    }
}
