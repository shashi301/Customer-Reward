package com.example.rewards.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CustomerDto {
    @NotNull(message = "Customer ID is required")
    @Min(value = 1, message = "Customer ID must be > 0")
    private Long id;

    @NotBlank(message = "Customer name cannot be blank")
    private String name;
}