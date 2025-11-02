package com.example.rewards.controller;

import com.example.rewards.entity.Customer;
import com.example.rewards.entity.Transaction;
import com.example.rewards.repository.CustomerRepository;
import com.example.rewards.repository.TransactionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Full integration test using in-memory H2 DB.
 */
@SpringBootTest
@AutoConfigureMockMvc
class RewardControllerFullIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        transactionRepository.deleteAll();
        customerRepository.deleteAll();

        // Create customers
        Customer john = Customer.builder().name("John Doe").build();
        Customer jane = Customer.builder().name("Jane Smith").build();

        customerRepository.save(john);
        customerRepository.save(jane);

        // Add transactions
        transactionRepository.save(Transaction.builder()
                .customer(john)
                .amount(120.0)
                .date(LocalDate.of(2025, 10, 15))
                .build());

        transactionRepository.save(Transaction.builder()
                .customer(john)
                .amount(200.0)
                .date(LocalDate.of(2025, 10, 20))
                .build());

        transactionRepository.save(Transaction.builder()
                .customer(jane)
                .amount(75.0)
                .date(LocalDate.of(2025, 10, 18))
                .build());
    }

    // ---------------------------------------------------------------------
    // TEST 1: GET /api/rewards/calculateRewardWithDefaultData
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("GET /api/rewards/calculateRewardWithDefaultData - returns correct total rewards")
    void testCalculateRewardsWithDefaultData() throws Exception {
        mockMvc.perform(get("/api/rewards/calculateRewardWithDefaultData"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].customerName").value("John Doe"))
                .andExpect(jsonPath("$[1].customerName").value("Jane Smith"))
                .andExpect(jsonPath("$[0].totalPoints").value(340)) // 120 → 90 pts, 200 → 300 pts
                .andExpect(jsonPath("$[1].totalPoints").value(25)); // 75 → 25 pts
    }

    // ---------------------------------------------------------------------
    // TEST 2: GET /api/rewards/{customerId}
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("GET /api/rewards/{customerId} - should return rewards for one customer")
    void testGetRewardByCustomerId() throws Exception {
        Customer john = customerRepository.findAll().get(0);

        mockMvc.perform(get("/api/rewards/" + john.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("John Doe"))
                .andExpect(jsonPath("$.totalPoints").value(340));
    }

    // ---------------------------------------------------------------------
    // TEST 3: POST /api/rewards/calculateReward with custom JSON
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("POST /api/rewards/calculateReward - calculates rewards from input JSON")
    void testPostCalculateRewardsCustomInput() throws Exception {
        String json = """
        {
          "customers": [
            { "id": 1, "name": "Alice" }
          ],
          "transactions": [
            { "amount": 120.5, "date": "2025-10-15", "customerId": 1 },
            { "amount": 200.0, "date": "2025-10-20", "customerId": 1 }
          ]
        }
        """;

        mockMvc.perform(post("/api/rewards/calculateReward")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].customerName").value("Alice"))
                .andExpect(jsonPath("$[0].totalPoints").value(341));
    }

    // ---------------------------------------------------------------------
    // TEST 4: POST /api/rewards/calculateReward - Invalid Input (Empty)
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("POST /api/rewards/calculateReward - should fail for empty lists")
    void testPostCalculateRewardsValidationFail() throws Exception {
        String invalidJson = """
        {
          "customers": [],
          "transactions": []
        }
        """;

        mockMvc.perform(post("/api/rewards/calculateReward")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    // ---------------------------------------------------------------------
    // TEST 5: GET /api/rewards/{customerId} - Not Found
    // ---------------------------------------------------------------------
    @Test
    @DisplayName("GET /api/rewards/{customerId} - returns 404 if not found")
    void testGetRewardByCustomerId_NotFound() throws Exception {
        mockMvc.perform(get("/api/rewards/999"))
                .andExpect(status().isNotFound());
    }
}
