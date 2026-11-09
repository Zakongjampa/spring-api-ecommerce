package com.learnStore.store.orders;

import lombok.Data;

@Data
public class OrderItemDto {
    private OrderProductDto product;
    private Integer quantity;


}
