
package com.paypal.transaction_service.client;



import com.paypal.transaction_service.dto.CaptureRequest;
import com.paypal.transaction_service.dto.CreditRequest;


import com.paypal.wallet_service.dto.DebitRequest;
import com.paypal.wallet_service.dto.HoldRequest;
import com.paypal.wallet_service.dto.HoldResponse;
import com.paypal.wallet_service.dto.WalletResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "wallet-service", url = "http://localhost:8083/api/v1/wallets")
public interface WalletClient {

    @PostMapping("/debit")
    WalletResponse debit(@RequestBody DebitRequest request);

    @PostMapping("/credit")
    WalletResponse credit(@RequestBody CreditRequest request);

    @PostMapping("/hold")
    HoldResponse placeHold(@RequestBody HoldRequest request);

    @PostMapping("/capture")
    WalletResponse capture(@RequestBody CaptureRequest request);

    @PostMapping("/release/{holdReference}")
    HoldResponse release(@PathVariable String holdReference);

    @GetMapping("/{userId}")
    WalletResponse getWallet(@PathVariable Long userId);
}
