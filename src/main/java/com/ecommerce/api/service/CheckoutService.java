package com.ecommerce.api.service;

import com.ecommerce.api.dto.CheckoutRequest;
import com.ecommerce.api.dto.CheckoutResponse;

public interface CheckoutService {
    CheckoutResponse checkout(String userEmail, CheckoutRequest request);
} 