package com.example.demo.dtos.claimant_dtos;

import java.util.UUID;

public record ClaimantSummary(

        UUID id,
        String firstName,
        String lastName

) { }
