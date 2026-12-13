package com.example.demo.dtos.claim_dtos;

import com.example.demo.entities.Claim;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record ClaimCreateRequestDto(

        @NotNull(message = "Claimant ID is required") UUID claimantId,

        @NotBlank(message = "Policy number is required")
        @Pattern(
                regexp = "^[A-Za-z0-9-]{8,16}$",
                message = "Policy number must be 8-16 letters, digits, or hyphens"
        )
        String policyNumber,

        @NotNull(message = "Claim Type is required")
        Claim.ClaimType type,

        @NotNull(message = "Amount is required")
        @Positive
        @Digits(integer = 15, fraction = 4)
        BigDecimal amount,

        @Size(max = 2500)
        String description

) { }
