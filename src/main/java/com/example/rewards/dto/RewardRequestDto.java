package com.example.rewards.dto;

import com.example.rewards.entity.Customer;
import com.example.rewards.entity.Transaction;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class RewardRequestDto {
    @NotEmpty(message = "Customer list cannot be empty")
    private List<@Valid CustomerDto> customers;

    @NotEmpty(message = "Transaction list cannot be empty")
    private List<@Valid TransactionDto> transactions;
}