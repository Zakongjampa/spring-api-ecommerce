package com.learnStore.store.services;

import com.learnStore.store.dto.AddItemToCartRequest;
import com.learnStore.store.dto.CartDto;
import com.learnStore.store.dto.CartItemDto;
import com.learnStore.store.dto.UpdateCartRequestItem;
import com.learnStore.store.entities.Cart;
import com.learnStore.store.exceptions.CartNotFoundException;
import com.learnStore.store.exceptions.ProductNotFoundException;
import com.learnStore.store.mappers.CartMapper;
import com.learnStore.store.repositories.CartRepository;
import com.learnStore.store.repositories.ProductRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@Service
public class CartService {
    CartRepository cartRepository;
    CartMapper cartMapper;

    ProductRepository productRepository;

    public CartDto createCart(){
        Cart cart = new Cart();
        cartRepository.save(cart);
        return cartMapper.toDto(cart);
    }

    public Cart addToCart(UUID id, AddItemToCartRequest request){
        var cart = cartRepository.findById(id).orElse(null);
        if (cart == null){
            throw new CartNotFoundException();
        }

        var product = productRepository.findById(request.getProductId()).orElse(null);
        if(product== null){
            throw new ProductNotFoundException();
        }

        var cartItem = cart.getCartItem(request.getProductId());
        if (cartItem != null){
            cartItem.setQuantity(cartItem.getQuantity() +1);
        }else{
            cart.addItem(product);
        }
        cartRepository.save(cart);
        return cart;
    }

    public CartDto getCart(UUID uuid){
        var cart = cartRepository.findById(uuid).orElse(null);
        if(cart == null){
            throw new CartNotFoundException();
        }
        return cartMapper.toDto(cart);
    }


    public CartItemDto updateCartItem(UUID cartId, Long productId, UpdateCartRequestItem request){
        // find the cart
        var cart = cartRepository.findById(cartId).orElse(null);
        if(cart == null){
            throw new CartNotFoundException();
        }

        var cartItem =cart.getCartItem(productId);

        if(cartItem != null){
            cartItem.setQuantity(request.getQuantity());
        }

        cartRepository.save(cart);
        return cartMapper.toDto(cartItem);
    }

    public void removeItem(UUID cartId, Long productId){
        var cart = cartRepository.findById(cartId).orElse(null);
        if(cart == null){
            throw new CartNotFoundException();
        }

        var cartItem = cart.getCartItem(productId);

        if (cartItem == null) {
            throw new  ProductNotFoundException();
        }
        cart.removeItem(cartItem);
        cartRepository.save(cart);

    }

    public void removeAllItems(UUID cartId){
        var cart =cartRepository.findById(cartId).orElse(null);
        if (cart == null)
            throw new CartNotFoundException();

        cart.clear();
        cartRepository.save(cart);
    }

    public List<CartDto> showAllItems(){
        var carts = cartRepository.findAll();

        return carts
                .stream()
                .map(cartMapper::toDto)
                .toList();
    }



}
