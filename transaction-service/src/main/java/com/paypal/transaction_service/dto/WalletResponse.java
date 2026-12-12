package com.paypal.transaction_service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@AllArgsConstructor
@Setter
@NoArgsConstructor
public class WalletResponse {
    private Long id;
    private  Long userId;
    private  String currency;
    private  Long balance;
    private Long availableBalance;
}
