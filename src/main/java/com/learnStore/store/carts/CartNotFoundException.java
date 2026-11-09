package com.learnStore.store.carts;

public class CartNotFoundException extends RuntimeException {
    public CartNotFoundException(){
        super("Cart is empty!");
    }
}
