package com.example.demo.controllers;

import com.example.demo.dtos.adjuster_dtos.AdjusterCreateRequestDto;
import com.example.demo.dtos.adjuster_dtos.AdjusterResponseDto;
import com.example.demo.dtos.adjuster_dtos.AdjusterUpdateRequestDto;
import com.example.demo.services.AdjusterService;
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
@RequestMapping("/api/adjusters")
public class AdjusterController {

    private final AdjusterService adjusterService;

    public AdjusterController(AdjusterService adjusterService) {
        this.adjusterService = adjusterService;
    }

    @PostMapping
    public ResponseEntity<AdjusterResponseDto> createAdjuster(@RequestBody @Valid AdjusterCreateRequestDto request) {
        AdjusterResponseDto created = adjusterService.createAdjuster(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdjusterResponseDto> getAdjusterById(@PathVariable UUID id) {
        return ResponseEntity.ok(adjusterService.getAdjusterById(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<AdjusterResponseDto> updateAdjuster(
            @PathVariable UUID id,
            @RequestBody @Valid AdjusterUpdateRequestDto updateRequestDto) {
        return ResponseEntity.ok(adjusterService.updateAdjuster(id, updateRequestDto));
    }

    @GetMapping("")
    public Page<AdjusterResponseDto> searchAdjustersByName(
            @RequestParam(required = false) String name,
            @PageableDefault(size = 20, sort = {"lastName", "firstName", "id"}) Pageable pageable) {
        return adjusterService.searchAdjustersByName(name, pageable);
    }

}
