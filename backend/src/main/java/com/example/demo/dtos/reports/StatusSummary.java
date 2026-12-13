package com.example.demo.dtos.reports;

import com.example.demo.entities.Claim;

import java.math.BigDecimal;

public record StatusSummary(

        Claim.ClaimStatus status,
        long claimCount,
        BigDecimal totalAmount

) { }
