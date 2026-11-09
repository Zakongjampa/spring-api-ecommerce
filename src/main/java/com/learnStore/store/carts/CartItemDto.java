package com.learnStore.store.carts;

import com.learnStore.store.products.Product;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartItemDto {
    private Product product;
    private Integer quantity;
    private BigDecimal totalPrice;

}
