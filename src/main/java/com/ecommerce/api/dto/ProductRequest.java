package com.ecommerce.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProductRequest {
    @NotBlank
    private String title;
    private String description;
    @NotNull
    @Min(0)
    private Double price;
    @NotBlank
    private String category;
    private String imageUrl;
    @NotNull
    @Min(0)
    private Integer stock;
} 