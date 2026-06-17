package com.refnet.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "seeker_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeekerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    private String linkedInUrl;

    private String collegeEmail;

    @Column(nullable = false)
    @Builder.Default
    private boolean collegeEmailVerified = false;

    private String resumePath;

    @Column(length = 2000)
    private String skills;

    @Column(length = 2000)
    private String bio;
}
