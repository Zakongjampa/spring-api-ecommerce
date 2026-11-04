package com.learnStore.store.dto;

import lombok.Data;

@Data
public class OrderItemDto {
    private OrderProductDto product;
    private Integer quantity;


}
