package com.example.demo.dtos.claim_dtos;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ClaimAssignAdjusterRequestDto(

        @NotNull
        UUID adjusterId

) { }
