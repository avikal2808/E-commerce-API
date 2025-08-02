package com.ecommerce.api.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderResponse {
    private Long id;
    private LocalDateTime createdAt;
    private Double totalAmount;
    private String status;
    private List<OrderItemResponse> items;
} 