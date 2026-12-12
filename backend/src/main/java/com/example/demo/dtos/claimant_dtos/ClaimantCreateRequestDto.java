package com.example.demo.dtos.claimant_dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClaimantCreateRequestDto(

        @NotBlank(message = "First name is required")
        @Size(max = 30) String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 30) String lastName

) { }
