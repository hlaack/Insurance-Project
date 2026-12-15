package com.example.demo.dtos.claim_dtos;

import com.example.demo.entities.Claim;
import jakarta.validation.constraints.NotNull;

public record ClaimStatusUpdateRequestDto(

        @NotNull(message = "Claim status is required")
        Claim.ClaimStatus status

) { }
