package com.ecommerce.api.controller;

import com.ecommerce.api.enums.OrderStatus;
import com.ecommerce.api.model.Order;
import com.ecommerce.api.model.OrderItem;
import com.ecommerce.api.model.Product;
import com.ecommerce.api.repository.OrderRepository;
import com.ecommerce.api.repository.ProductRepository;
import com.ecommerce.api.service.EmailService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/stripe/webhook")
public class StripeWebhookController {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final EmailService emailService;

    @Value("${stripe.webhook.secret}")
    private String endpointSecret;

    public StripeWebhookController(OrderRepository orderRepository,
                                   ProductRepository productRepository,
                                   EmailService emailService) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.emailService = emailService;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<String> handleStripeWebhook(@RequestHeader("Stripe-Signature") String sigHeader,
                                                      @RequestBody String payload) {
        Event event;
        try {
            event = Webhook.constructEvent(payload, sigHeader, endpointSecret);
        } catch (SignatureVerificationException e) {
            return ResponseEntity.badRequest().body("Invalid signature");
        }
        if ("payment_intent.succeeded".equals(event.getType()) || "payment_intent.payment_failed".equals(event.getType())) {
            PaymentIntent paymentIntent = (PaymentIntent) event.getDataObjectDeserializer().getObject().orElse(null);
            if (paymentIntent == null) {
                return ResponseEntity.badRequest().body("Invalid payment intent");
            }
            String paymentIntentId = paymentIntent.getId();
            Optional<Order> orderOpt = orderRepository.findAll().stream()
                    .filter(o -> paymentIntentId.equals(o.getPaymentIntentId()))
                    .findFirst();
            if (orderOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("Order not found");
            }
            Order order = orderOpt.get();
            if ("payment_intent.succeeded".equals(event.getType())) {
                // Deduct inventory with optimistic locking
                synchronized (this) {
                    for (OrderItem item : order.getOrderItems()) {
                        Product product = item.getProduct();
                        product = productRepository.findById(product.getId()).orElse(product);
                        if (product.getStock() < item.getQuantity()) {
                            return ResponseEntity.status(409).body("Insufficient stock for product: " + product.getTitle());
                        }
                        product.setStock(product.getStock() - item.getQuantity());
                        if (product.getStock() == 0) {
                            product.setOutOfStock(true);
                        }
                        productRepository.save(product);
                    }
                }
                order.setStatus(OrderStatus.PAID);
                order.setPaymentStatus("succeeded");
                orderRepository.save(order);
                emailService.sendOrderConfirmationEmail(order);
            } else if ("payment_intent.payment_failed".equals(event.getType())) {
                order.setStatus(OrderStatus.FAILED);
                order.setPaymentStatus("failed");
                orderRepository.save(order);
            }
        }
        return ResponseEntity.ok("Webhook handled");
    }
} 