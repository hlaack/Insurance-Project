package com.example.demo.controllers;

import com.example.demo.dtos.claimant_dtos.ClaimantCreateRequestDto;
import com.example.demo.dtos.claimant_dtos.ClaimantResponseDto;
import com.example.demo.dtos.claimant_dtos.ClaimantUpdateRequestDto;
import com.example.demo.services.ClaimantService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/claimants")
public class ClaimantController {

    private final ClaimantService claimantService;

    public ClaimantController(ClaimantService claimantService) {
        this.claimantService = claimantService;
    }

    @PostMapping
    public ResponseEntity<ClaimantResponseDto> createClaimant(@RequestBody @Valid ClaimantCreateRequestDto request) {
        ClaimantResponseDto created = claimantService.createClaimant(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClaimantResponseDto> getClaimantById(@PathVariable UUID id) {
        return ResponseEntity.ok(claimantService.getClaimantById(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ClaimantResponseDto> updateClaimant(@PathVariable UUID id, @RequestBody @Valid ClaimantUpdateRequestDto updateRequestDto) {
        return ResponseEntity.ok(claimantService.updateClaimant(id, updateRequestDto));
    }

    @GetMapping("")
    public Page<ClaimantResponseDto> searchClaimantsByName(
            @RequestParam(required = false) String name,
            @PageableDefault(size = 20, sort = {"lastName", "firstName", "id"}) Pageable pageable) {
        return claimantService.searchClaimantsByName(name, pageable);
    }

}
