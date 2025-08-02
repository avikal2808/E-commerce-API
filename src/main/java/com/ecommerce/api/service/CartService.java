package com.ecommerce.api.service;

import com.ecommerce.api.dto.AddToCartRequest;
import com.ecommerce.api.dto.CartResponse;

public interface CartService {
    CartResponse addToCart(String userEmail, AddToCartRequest request);
    CartResponse updateQuantity(String userEmail, Long itemId, int quantity);
    void removeItem(String userEmail, Long itemId);
    CartResponse getCart(String userEmail);
} 