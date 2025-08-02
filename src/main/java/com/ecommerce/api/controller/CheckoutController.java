package com.ecommerce.api.controller;

import com.ecommerce.api.dto.CheckoutRequest;
import com.ecommerce.api.dto.CheckoutResponse;
import com.ecommerce.api.service.CheckoutService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {
    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping
    public ResponseEntity<CheckoutResponse> checkout(Authentication authentication, @Valid @RequestBody CheckoutRequest request) {
        String userEmail = authentication.getName();
        CheckoutResponse response = checkoutService.checkout(userEmail, request);
        return ResponseEntity.ok(response);
    }
} 