package com.example.rewards.service;

import com.example.rewards.dto.CustomerDto;
import com.example.rewards.dto.TransactionDto;
import com.example.rewards.entity.Customer;
import com.example.rewards.entity.RewardSummary;
import com.example.rewards.entity.Transaction;
import com.example.rewards.exceptions.RewardServiceException;
import com.example.rewards.exceptions.ResourceNotFoundException;
import com.example.rewards.repository.CustomerRepository;
import com.example.rewards.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RewardService {

    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;

    public RewardService(CustomerRepository customerRepository, TransactionRepository transactionRepository) {
        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
    }

    // ---------------------------------------------------------------
    // POINT CALCULATION LOGIC
    // ---------------------------------------------------------------
    private int calculatePoints(double amount) {
        if (amount < 0) {
            throw new RewardServiceException("Transaction amount cannot be negative");
        }

        int points = 0;
        if (amount > 100) {
            points += (int) (2 * (amount - 100));
            amount = 100;
        }
        if (amount > 50) {
            points += (int) (amount - 50);
        }
        return points;
    }

    // ---------------------------------------------------------------
    // CALCULATE REWARDS FROM DATABASE
    // ---------------------------------------------------------------
    public List<RewardSummary> calculateRewards() {
        try {
            List<Customer> customers = customerRepository.findAll();
            if (customers == null || customers.isEmpty()) {
                throw new ResourceNotFoundException("No customers found in the database.");
            }

            return customers.stream()
                    .map(customer -> {
                        List<Transaction> transactions = transactionRepository.findByCustomerId(customer.getId());
                        if (transactions == null) transactions = Collections.emptyList();

                        Map<String, Integer> monthlyPoints = new HashMap<>();
                        int totalPoints = 0;

                        for (Transaction txn : transactions) {
                            int points = calculatePoints(txn.getAmount());
                            String month = txn.getDate().getMonth()
                                    .getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
                            monthlyPoints.merge(month, points, Integer::sum);
                            totalPoints += points;
                        }

                        return new RewardSummary(customer.getName(), monthlyPoints, totalPoints);
                    })
                    .collect(Collectors.toList());

        } catch (ResourceNotFoundException ex) {
            throw ex; // rethrow so it can be handled globally
        } catch (Exception ex) {
            throw new RewardServiceException("Error calculating rewards: " + ex.getMessage(), ex);
        }
    }

    // ---------------------------------------------------------------
    // GET REWARDS FOR SPECIFIC CUSTOMER FROM DB
    // ---------------------------------------------------------------
    public RewardSummary getRewardByCustomerIdFromDb(Long customerId) {
        try {
            Customer c = customerRepository.findById(customerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));

            List<Transaction> txns = transactionRepository.findByCustomerId(c.getId());
            if (txns == null || txns.isEmpty()) {
                throw new ResourceNotFoundException("No transactions found for customer ID: " + customerId);
            }

            Map<String, Integer> monthlyPoints = new HashMap<>();
            int total = 0;
            for (Transaction t : txns) {
                int p = calculatePoints(t.getAmount());
                String month = t.getDate().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
                monthlyPoints.merge(month, p, Integer::sum);
                total += p;
            }

            return new RewardSummary(c.getName(), monthlyPoints, total);
        } catch (ResourceNotFoundException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new RewardServiceException("Error fetching customer rewards: " + ex.getMessage(), ex);
        }
    }

    // ---------------------------------------------------------------
    // CALCULATE REWARDS USING CUSTOM JSON INPUT
    // ---------------------------------------------------------------
    public List<RewardSummary> calculateRewardsWithCustomInput(
            List<CustomerDto> customersDto,
            List<TransactionDto> transactionsDto) {

        try {
            if (customersDto == null || customersDto.isEmpty()) {
                throw new RewardServiceException("Customer list cannot be empty.");
            }

            Map<Long, List<TransactionDto>> txByCustomer = transactionsDto == null
                    ? Collections.emptyMap()
                    : transactionsDto.stream().collect(Collectors.groupingBy(TransactionDto::getCustomerId));

            List<RewardSummary> summaries = new ArrayList<>();

            for (CustomerDto c : customersDto) {
                List<TransactionDto> txns = txByCustomer.getOrDefault(c.getId(), Collections.emptyList());
                Map<String, Integer> monthlyPoints = new HashMap<>();
                int total = 0;

                for (TransactionDto t : txns) {
                    int p = calculatePoints(t.getAmount());
                    String month = t.getDate().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
                    monthlyPoints.merge(month, p, Integer::sum);
                    total += p;
                }

                summaries.add(new RewardSummary(c.getName(), monthlyPoints, total));
            }

            return summaries;

        } catch (RewardServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new RewardServiceException("Error calculating rewards from custom input: " + ex.getMessage(), ex);
        }
    }
}
