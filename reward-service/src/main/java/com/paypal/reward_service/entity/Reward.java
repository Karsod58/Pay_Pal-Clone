package com.paypal.reward_service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;
@Getter
@Setter
@Entity
@Table(name="reward")
public class Reward {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
private   Long id;
    private Long userId;
    private  Double points;
    private LocalDateTime sentAt;
    @Column(unique = true)
    private  Long transactionId;
}
