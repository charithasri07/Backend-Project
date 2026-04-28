package com.tribalart.service;

import com.tribalart.model.Cart;

public interface CartService {
    Cart getCartByCustomerId(Long customerId);
    Cart addToCart(Long customerId, Long productId, int quantity);
    Cart removeFromCart(Long customerId, Long productId);
    Cart updateCartItemQuantity(Long customerId, Long productId, int quantity);
    void clearCart(Long customerId);
}
