package com.example.rewards.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Map;

@Data
@AllArgsConstructor
public class RewardSummary {
    private String customerName;
    private Map<String, Integer> monthlyPoints;
    private int totalPoints;
}