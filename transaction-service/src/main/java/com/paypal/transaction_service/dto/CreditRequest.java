package com.paypal.transaction_service.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreditRequest {
    private  Long userId;
    private String currency;
    private Long amount;
}
