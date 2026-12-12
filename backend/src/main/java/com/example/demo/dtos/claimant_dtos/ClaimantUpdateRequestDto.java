package com.example.demo.dtos.claimant_dtos;

import jakarta.validation.constraints.Size;

public record ClaimantUpdateRequestDto(

        @Size(max = 30) String firstName,

        @Size(max = 30) String lastName

) { }
