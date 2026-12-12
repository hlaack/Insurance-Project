package com.example.demo.dtos.adjuster_dtos;

import java.util.UUID;

public record AdjusterResponseDto(

        UUID id,
        String firstName,
        String lastName

) { }
