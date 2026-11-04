package com.learnStore.store.mappers;

import com.learnStore.store.dto.OrderDto;
import com.learnStore.store.dto.OrderItemDto;
import com.learnStore.store.entities.Order;
import com.learnStore.store.entities.OrderItem;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface OrderMapper {

    OrderDto toDto(Order order);
    OrderItemDto toDto(OrderItem orderItem);
}
