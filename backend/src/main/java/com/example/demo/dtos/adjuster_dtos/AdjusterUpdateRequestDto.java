package com.example.demo.dtos.adjuster_dtos;

import jakarta.validation.constraints.Size;

public record AdjusterUpdateRequestDto(

        @Size(max = 30) String firstName,

        @Size(max = 30) String lastName

) { }
