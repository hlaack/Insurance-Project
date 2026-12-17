package com.example.demo.controllers;

import com.example.demo.dtos.claim_dtos.*;
import com.example.demo.services.ClaimService;
import jakarta.validation.Valid;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.awt.print.Pageable;
import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping
    public ResponseEntity<ClaimResponseDto> createClaim(@RequestBody @Valid ClaimCreateRequestDto request) {
        ClaimResponseDto created = claimService.createClaim(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();

        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClaimResponseDto> getClaimById(@PathVariable UUID id) {
        return ResponseEntity.ok(claimService.getClaimById(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ClaimResponseDto> updateClaim (
            @PathVariable UUID id,
            @RequestBody @Valid ClaimUpdateRequestDto updateRequestDto
            ) {

        return ResponseEntity.ok(claimService.updateClaim(id, updateRequestDto));
    }

    @PatchMapping("/status/{id}")
    public ResponseEntity<ClaimResponseDto> updateStatus (
            @PathVariable UUID id,
            @RequestBody @Valid ClaimStatusUpdateRequestDto statusUpdateRequestDto
            ) {

        return ResponseEntity.ok(claimService.updateStatus(id, statusUpdateRequestDto));
    }

    @PatchMapping("/assignment/{id}")
    public ResponseEntity<ClaimResponseDto> assignAdjuster (
            @PathVariable UUID id,
            @RequestBody @Valid ClaimAssignAdjusterRequestDto assignAdjusterRequestDto
            ) {

        return ResponseEntity.ok(claimService.assignAdjuster(id, assignAdjusterRequestDto));
    }

    @GetMapping("/search")
    public ResponseEntity<ClaimResponseDto> searchClaims (
            // ClaimSearchCriteria object here (criteria)
            @PageableDefault(size = 20)Pageable pageable
            ) {
        // TODO: Figure out how to create ClaimSearchCriteria object.

        return claimService.searchClaims(criteria, pageable);
    }

}
