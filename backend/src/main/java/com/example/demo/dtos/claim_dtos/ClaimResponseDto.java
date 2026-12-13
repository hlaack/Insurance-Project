package com.example.demo.dtos.claim_dtos;

import com.example.demo.dtos.adjuster_dtos.AdjusterSummary;
import com.example.demo.dtos.claimant_dtos.ClaimantSummary;
import com.example.demo.entities.Claim;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ClaimResponseDto(

        UUID id,
        ClaimantSummary claimant,
        AdjusterSummary adjuster,
        String policyNumber,
        Instant createdAt,
        Instant updatedAt,
        Claim.ClaimType type,
        BigDecimal amount,
        String description,
        Claim.ClaimStatus status

) { }
