package com.example.rewards.controller;

import com.example.rewards.dto.RewardRequestDto;
import com.example.rewards.entity.RewardSummary;

import com.example.rewards.service.RewardService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rewards")
public class RewardController {

    private final RewardService rewardService;

    public RewardController(RewardService rewardService) {
        this.rewardService = rewardService;
    }


    @PostMapping("/calculateReward")
    public ResponseEntity<List<RewardSummary>> calculateRewards(@Validated @RequestBody RewardRequestDto request) {
        List<RewardSummary> summaries = rewardService.calculateRewardsWithCustomInput(request.getCustomers(), request.getTransactions());
        return ResponseEntity.ok(summaries);
    }

    @GetMapping("/calculateRewardWithDefaultData")
    public List<RewardSummary> calculateRewards() {

        return rewardService.calculateRewards();
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<RewardSummary> getRewardByCustomer(@PathVariable Long customerId) {
        RewardSummary summary = rewardService.getRewardByCustomerIdFromDb(customerId);
        if (summary == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(summary);
    }




}