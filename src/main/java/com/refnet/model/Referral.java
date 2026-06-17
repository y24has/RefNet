package com.refnet.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "referrals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Referral {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "referral_request_id", nullable = false, unique = true)
    private ReferralRequest referralRequest;

    @Column(nullable = false)
    private LocalDateTime referredAt;

    @Column(nullable = false)
    @Builder.Default
    private boolean hired = false;

    @Column(nullable = false)
    @Builder.Default
    private boolean bonusPaid = false;

    @PrePersist
    protected void onCreate() {
        referredAt = LocalDateTime.now();
    }
}
