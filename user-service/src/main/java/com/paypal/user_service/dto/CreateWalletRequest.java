package com.paypal.user_service.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class CreateWalletRequest {
    private  Long userId;
    private String currency;
}
