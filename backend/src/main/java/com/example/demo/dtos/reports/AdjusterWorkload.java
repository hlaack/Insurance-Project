package com.example.demo.dtos.reports;

import java.util.UUID;

public record AdjusterWorkload(

        UUID adjusterId,
        String firstName,
        String lastName,
        long openClaims

) { }
