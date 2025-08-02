package com.ecommerce.api.service;

import com.ecommerce.api.model.User;
import com.ecommerce.api.dto.OrderResponse;
import java.util.List;

public interface OrderService {
    List<OrderResponse> getOrdersForUser(String userEmail);
    List<OrderResponse> getAllOrders();
} 