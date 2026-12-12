package com.paypal.wallet_service.scheduler;

import com.paypal.wallet_service.entity.WalletHold;
import com.paypal.wallet_service.repository.WalletHoldRepository;
import com.paypal.wallet_service.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import  java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class HoldExpiryScheduler {
    private  final WalletHoldRepository walletHoldRepository;
    private  final WalletService walletService;

    public  void expireOldHolds(){
        LocalDateTime now= LocalDateTime.now();
        List<WalletHold>  expired= walletHoldRepository.findByStatusAndExpiresAtBefore("ACTIVE",now);
        for(WalletHold hold: expired){
            String ref=hold.getHoldReference();
            try {
                walletService.releaseHold(ref);
                System.out.println("Expired hold release"+ref);

            } catch (Exception e) {
                System.err.println("Failed to release expired hold"+ref+" : "+e.getMessage());
            }
        }
    }

}
