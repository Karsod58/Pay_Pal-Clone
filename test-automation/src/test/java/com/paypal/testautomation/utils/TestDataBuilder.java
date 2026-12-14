package com.paypal.testautomation.utils;

import com.paypal.testautomation.models.*;
import java.math.BigDecimal;
import java.util.Random;
import java.util.UUID;

/**
 * Utility class for building test data
 */
public class TestDataBuilder {
    
    private static final Random random = new Random();
    
    public static SignupRequest buildSignupRequest() {
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);
        return SignupRequest.builder()
                .name("Test User " + uniqueId)
                .email("testuser" + uniqueId + "@paypal.com")
                .password("Test@1234")
                .phoneNumber("1234567890")
                .build();
    }
    
    public static SignupRequest buildSignupRequest(String email, String password) {
        return SignupRequest.builder()
                .name("Test User")
                .email(email)
                .password(password)
                .phoneNumber("1234567890")
                .build();
    }
    
    public static LoginRequest buildLoginRequest(String email, String password) {
        return LoginRequest.builder()
                .email(email)
                .password(password)
                .build();
    }
    
    public static WalletRequest buildWalletRequest(Long userId) {
        return WalletRequest.builder()
                .userId(userId)
                .currency("INR")
                .build();
    }
    
    public static WalletOperationRequest buildCreditRequest(Long userId, BigDecimal amount, String description) {
        return WalletOperationRequest.builder()
                .userId(userId)
                .currency("INR")
                .amount(amount.longValueExact())
                .description(description)
                .build();
    }
    
    public static WalletOperationRequest buildDebitRequest(Long userId, BigDecimal amount, String description) {
        return WalletOperationRequest.builder()
                .userId(userId)
                .currency("INR")
                .amount(amount.longValueExact())
                .description(description)
                .build();
    }
    
    public static TransactionRequest buildTransactionRequest(Long senderId, Long receiverId, BigDecimal amount) {
        return TransactionRequest.builder()
                .senderId(senderId)
                .receiverId(receiverId)
                .amount(amount)
                .description("Test transaction")
                .build();
    }
    
    public static NotificationRequest buildNotificationRequest(Long userId, String message) {
        return NotificationRequest.builder()
                .userId(userId)
                .message(message)
                .build();
    }
    
    public static String generateRandomEmail() {
        return "user" + System.currentTimeMillis() + "@test.com";
    }
    
    public static BigDecimal generateRandomAmount(int min, int max) {
        return BigDecimal.valueOf(random.nextInt(max - min + 1) + min);
    }
}
