package com.ecommerce.api.service;

import com.ecommerce.api.model.Order;

public interface EmailService {
    void sendOrderConfirmationEmail(Order order);
} 