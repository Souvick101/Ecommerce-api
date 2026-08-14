package com.ecommerce.service;

import com.ecommerce.dto.cart.CartItemRequest;
import com.ecommerce.dto.cart.CartResponse;
import com.ecommerce.dto.cart.UpdateCartItemRequest;

public interface CartService {
    CartResponse getCartForUser(String userEmail);
    CartResponse addItemToCart(String userEmail, CartItemRequest request);
    CartResponse updateCartItemQuantity(String userEmail, Long productId, UpdateCartItemRequest request);
    CartResponse removeItemFromCart(String userEmail, Long productId);
    void clearCart(String userEmail);
}
