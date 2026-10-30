package com.learnStore.store.mappers;

import com.learnStore.store.dto.CartDto;
import com.learnStore.store.dto.CartItemDto;
import com.learnStore.store.entities.Cart;
import com.learnStore.store.entities.CartItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CartMapper {
    @Mapping(target = "totalPrice", expression = "java(cart.getTotalPrice())")
    CartDto toDto(Cart cart);

    @Mapping(target = "totalPrice", expression = "java(cartItem.getTotalPrice())")
    CartItemDto toDto(CartItem cartItem);
}
