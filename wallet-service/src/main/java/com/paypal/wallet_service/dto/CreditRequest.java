package com.paypal.wallet_service.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class CreditRequest {
    private   Long userId;
    private String currency;
    private Long amount;
}
