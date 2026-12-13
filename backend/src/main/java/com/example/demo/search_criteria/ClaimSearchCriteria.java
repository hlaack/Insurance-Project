package com.example.demo.search_criteria;

import com.example.demo.entities.Claim;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ClaimSearchCriteria(

        List<Claim.ClaimStatus> statuses,
        List<Claim.ClaimType> types,
        UUID claimantId,
        UUID adjusterId,
        Boolean unassigned,
        @Size(max = 30) String claimantName,
        @Size(max = 30) String adjusterName,
        @Size(max = 16) String policyNumber,
        @PositiveOrZero BigDecimal minAmount,
        @PositiveOrZero BigDecimal maxAmount,
        LocalDate createdFrom,
        LocalDate createdTo,
        @Positive Integer olderThanDays,
        @Positive Integer inactiveDays,
        @Size(max = 255) String description

) { }
