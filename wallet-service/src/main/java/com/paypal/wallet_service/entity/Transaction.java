package com.paypal.wallet_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name="transactions")
public class Transaction {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;
@Column(nullable = false)
private Long walletId;
@Column(nullable = false)
private  String type;
@Column(nullable = false)
private  Long amount;
    @Column(nullable = false)
    private  String status;
    @Column(nullable = false)
private LocalDate createdAt;

    public Transaction(Long id, String credit, Long amount, String success) {
        this.id=id;
        this.status=success;
        this.amount=amount;
        this.type=credit;
    }
}
