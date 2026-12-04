package com.example.basic_e_banking_ms.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CibilScore {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long customerId;

    @Column(nullable = false)
    private Integer score;

    private LocalDateTime lastUpdated;

    private Integer totalLoans;
    private Integer timelyClosedLoans;
    private Integer defaultedLoans;

    public CibilScore(Long customerId, Integer score) {
        this.customerId = customerId;
        this.score = score;
        this.lastUpdated = LocalDateTime.now();
    }
}