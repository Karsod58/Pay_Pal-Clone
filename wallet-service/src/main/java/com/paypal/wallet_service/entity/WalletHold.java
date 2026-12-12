package com.paypal.wallet_service.entity;

import jakarta.persistence.*;
import jdk.jfr.Enabled;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
@Getter
@Setter
@Entity
@Table(name = "wallet_holds")
public class WalletHold {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private  Long id;
    @ManyToOne(optional = true)
    @JoinColumn(name = "wallet_id")
    private Wallet wallet;
    @Column(nullable = false)
    private  String holdReference;
    @Column(nullable = false)
    private  Long amount;
    @Column(nullable = false)
    private  String status="ACTIVE";
    private LocalDateTime createdAt= LocalDateTime.now();
    private LocalDateTime expiresAt;


}

