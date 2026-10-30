package com.learnStore.store.dto;

import com.learnStore.store.entities.Product;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartItemDto {
    private Product product;
    private Integer quantity;
    private BigDecimal totalPrice;

}
