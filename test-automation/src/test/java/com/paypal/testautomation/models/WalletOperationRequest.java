package com.paypal.testautomation.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletOperationRequest {
    private Long userId;
    private String currency;
    private Long amount;
    private String description;
}
