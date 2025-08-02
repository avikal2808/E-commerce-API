package com.ecommerce.api.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderItemResponse {
    private Long productId;
    private String title;
    private Double price;
    private Integer quantity;
    private Double subtotal;
} 