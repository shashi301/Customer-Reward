package com.example.rewards.service;

import com.example.rewards.dto.CustomerDto;
import com.example.rewards.dto.TransactionDto;
import com.example.rewards.entity.Customer;
import com.example.rewards.entity.RewardSummary;
import com.example.rewards.entity.Transaction;
import com.example.rewards.exceptions.ResourceNotFoundException;
import com.example.rewards.exceptions.RewardServiceException;
import com.example.rewards.repository.CustomerRepository;
import com.example.rewards.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

class RewardServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private RewardService rewardService;

    private Customer customer1;
    private Transaction txn1, txn2;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        customer1 = Customer.builder().id(1L).name("John Doe").build();
        txn1 = Transaction.builder().id(1L).amount(120.0)
                .date(LocalDate.of(2025, 10, 10)).customer(customer1).build();
        txn2 = Transaction.builder().id(2L).amount(80.0)
                .date(LocalDate.of(2025, 10, 20)).customer(customer1).build();
    }

    // ------------------------------------------------------------------------
    // TEST CASES FOR calculatePoints() (implicitly tested via reward methods)
    // ------------------------------------------------------------------------

    @Test
    @DisplayName("Should calculate rewards correctly for DB customers and transactions")
    void testCalculateRewardsFromDatabase_Success() {
        when(customerRepository.findAll()).thenReturn(List.of(customer1));
        when(transactionRepository.findByCustomerId(1L)).thenReturn(List.of(txn1, txn2));

        List<RewardSummary> result = rewardService.calculateRewards();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getCustomerName());
        assertTrue(result.get(0).getTotalPoints() > 0);
        assertThat(result.get(0).getMonthlyPoints()).containsKey("Oct");

        verify(customerRepository, times(1)).findAll();
        verify(transactionRepository, times(1)).findByCustomerId(1L);
    }

    @Test
    @DisplayName("Should throw exception if no customers found in DB")
    void testCalculateRewards_NoCustomersFound() {
        when(customerRepository.findAll()).thenReturn(Collections.emptyList());

        assertThrows(ResourceNotFoundException.class, () -> rewardService.calculateRewards());
    }

    @Test
    @DisplayName("Should handle exception when repository fails")
    void testCalculateRewards_RepositoryException() {
        when(customerRepository.findAll()).thenThrow(new RuntimeException("DB error"));

        assertThrows(RewardServiceException.class, () -> rewardService.calculateRewards());
    }

    // ------------------------------------------------------------------------
    // TEST CASES FOR getRewardByCustomerIdFromDb()
    // ------------------------------------------------------------------------

    @Test
    @DisplayName("Should calculate rewards for valid customer by ID")
    void testGetRewardByCustomerIdFromDb_Success() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer1));
        when(transactionRepository.findByCustomerId(1L)).thenReturn(List.of(txn1, txn2));

        RewardSummary summary = rewardService.getRewardByCustomerIdFromDb(1L);

        assertNotNull(summary);
        assertEquals("John Doe", summary.getCustomerName());
        assertTrue(summary.getTotalPoints() > 0);
    }

    @Test
    @DisplayName("Should throw exception if customer not found by ID")
    void testGetRewardByCustomerIdFromDb_CustomerNotFound() {
        when(customerRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> rewardService.getRewardByCustomerIdFromDb(10L));
    }

    @Test
    @DisplayName("Should throw exception if no transactions found for customer")
    void testGetRewardByCustomerIdFromDb_NoTransactions() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer1));
        when(transactionRepository.findByCustomerId(1L)).thenReturn(Collections.emptyList());

        assertThrows(ResourceNotFoundException.class, () -> rewardService.getRewardByCustomerIdFromDb(1L));
    }

    @Test
    @DisplayName("Should wrap unexpected exception in RewardServiceException")
    void testGetRewardByCustomerIdFromDb_UnexpectedError() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer1));
        when(transactionRepository.findByCustomerId(1L)).thenThrow(new RuntimeException("DB crash"));

        assertThrows(RewardServiceException.class, () -> rewardService.getRewardByCustomerIdFromDb(1L));
    }

    // ------------------------------------------------------------------------
    // TEST CASES FOR calculateRewardsWithCustomInput()
    // ------------------------------------------------------------------------

    @Test
    @DisplayName("Should calculate rewards correctly from custom input DTOs")
    void testCalculateRewardsWithCustomInput_Success() {
        CustomerDto c1 = new CustomerDto();
        c1.setId(1L);
        c1.setName("John");

        TransactionDto t1 = new TransactionDto();
        t1.setAmount(120.0);
        t1.setDate(LocalDate.of(2025, 10, 10));
        t1.setCustomerId(1L);

        List<RewardSummary> result = rewardService.calculateRewardsWithCustomInput(List.of(c1), List.of(t1));

        assertEquals(1, result.size());
        assertEquals("John", result.get(0).getCustomerName());
        assertTrue(result.get(0).getTotalPoints() > 0);
    }

    @Test
    @DisplayName("Should return 0 points for customers without transactions")
    void testCalculateRewardsWithCustomInput_NoTransactions() {
        CustomerDto c1 = new CustomerDto();
        c1.setId(1L);
        c1.setName("John");

        List<RewardSummary> result = rewardService.calculateRewardsWithCustomInput(List.of(c1), Collections.emptyList());

        assertEquals(1, result.size());
        assertEquals(0, result.get(0).getTotalPoints());
    }

    @Test
    @DisplayName("Should throw exception for empty customer list")
    void testCalculateRewardsWithCustomInput_EmptyCustomers() {
        assertThrows(RewardServiceException.class,
                () -> rewardService.calculateRewardsWithCustomInput(Collections.emptyList(), Collections.emptyList()));
    }

    @Test
    @DisplayName("Should throw RewardServiceException on unexpected error in custom input")
    void testCalculateRewardsWithCustomInput_UnexpectedError() {
        assertThrows(RewardServiceException.class,
                () -> rewardService.calculateRewardsWithCustomInput(null, null));
    }

    // ------------------------------------------------------------------------
    // TEST CASE FOR NEGATIVE TRANSACTION AMOUNT
    // ------------------------------------------------------------------------

    @Test
    @DisplayName("Should throw exception for negative transaction amount")
    void testNegativeTransactionAmount() {
        TransactionDto badTxn = new TransactionDto();
        badTxn.setCustomerId(1L);
        badTxn.setAmount(-100.0);
        badTxn.setDate(LocalDate.of(2025, 10, 10));

        CustomerDto c = new CustomerDto();
        c.setId(1L);
        c.setName("John");

        assertThrows(RewardServiceException.class,
                () -> rewardService.calculateRewardsWithCustomInput(List.of(c), List.of(badTxn)));
    }
}
