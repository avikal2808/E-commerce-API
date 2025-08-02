package com.ecommerce.api.service.impl;

import com.ecommerce.api.dto.CheckoutRequest;
import com.ecommerce.api.dto.CheckoutResponse;
import com.ecommerce.api.exception.ResourceNotFoundException;
import com.ecommerce.api.model.Cart;
import com.ecommerce.api.model.CartItem;
import com.ecommerce.api.model.Order;
import com.ecommerce.api.model.OrderItem;
import com.ecommerce.api.model.User;
import com.ecommerce.api.repository.CartRepository;
import com.ecommerce.api.repository.OrderRepository;
import com.ecommerce.api.repository.UserRepository;
import com.ecommerce.api.service.CheckoutService;
import com.stripe.Stripe;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CheckoutServiceImpl implements CheckoutService {
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    @Value("${stripe.secret.key}")
    private String stripeSecretKey;

    public CheckoutServiceImpl(CartRepository cartRepository, 
                             OrderRepository orderRepository, 
                             UserRepository userRepository) {
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public CheckoutResponse checkout(String userEmail, CheckoutRequest request) {
        Stripe.apiKey = stripeSecretKey;
        
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
        
        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }
        
        double totalAmount = cart.getItems().stream()
                .mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity())
                .sum();
        
        try {
            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                    .setAmount((long) (totalAmount * 100)) // Convert to cents
                    .setCurrency("usd")
                    .setDescription("E-commerce order")
                    .build();
            
            PaymentIntent paymentIntent = PaymentIntent.create(params);
            
            Order order = Order.builder()
                    .user(user)
                    .totalAmount(totalAmount)
                    .paymentIntentId(paymentIntent.getId())
                    .status(com.ecommerce.api.enums.OrderStatus.PENDING)
                    .paymentStatus("pending")
                    .createdAt(LocalDateTime.now())
                    .build();
            
            List<OrderItem> orderItems = cart.getItems().stream()
                    .map(this::toOrderItem)
                    .collect(Collectors.toList());
            order.setOrderItems(orderItems);
            
            orderRepository.save(order);
            
            return new CheckoutResponse(paymentIntent.getClientSecret());
                    
        } catch (Exception e) {
            throw new RuntimeException("Payment processing failed", e);
        }
    }
    
    private OrderItem toOrderItem(CartItem cartItem) {
        return OrderItem.builder()
                .product(cartItem.getProduct())
                .quantity(cartItem.getQuantity())
                .price(cartItem.getProduct().getPrice())
                .build();
    }
} 