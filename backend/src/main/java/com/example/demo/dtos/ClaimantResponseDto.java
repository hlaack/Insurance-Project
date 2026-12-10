package com.example.demo.dtos;

import java.util.UUID;

public record ClaimantResponseDto(

        UUID id,
        String firstName,
        String lastName

) { }
