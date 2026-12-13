package com.example.demo.dtos.claim_dtos;

import com.example.demo.entities.Claim;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ClaimUpdateRequestDto(

        @Pattern(
                regexp = "^[A-Za-z0-9-]{8,16}$",
                message = "Policy number must be 8-16 letters, digits, or hyphens"
        )
        String policyNumber,

        Claim.ClaimType type,

        @Positive
        @Digits(integer = 15, fraction = 4)
        BigDecimal amount,

        @Size(max = 2500)
        String description

) { }
