package com.paypal.wallet_service.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class DebitRequest {
    private   Long userId;
    private String currency;
    private Long amount;
}
