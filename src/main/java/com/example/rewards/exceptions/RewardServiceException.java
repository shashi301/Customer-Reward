package com.example.rewards.exceptions;

public class RewardServiceException extends RuntimeException {

    public RewardServiceException(String message) {
        super(message);
    }

    public RewardServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
