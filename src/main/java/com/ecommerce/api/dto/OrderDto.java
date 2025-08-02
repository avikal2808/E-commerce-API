package com.ecommerce.api.dto;

import lombok.Data;
import java.util.List;

@Data
public class OrderDto {
    private Long id;
    private Long userId;
    private List<Long> cartItemIds;
    private Double total;
    private String status;
} 