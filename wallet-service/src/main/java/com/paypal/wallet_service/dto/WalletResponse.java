package com.paypal.wallet_service.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class WalletResponse {
    private Long id;
    private Long userId;
    private String currency;
    private  Long balance;
    private Long availableBalance;

}
