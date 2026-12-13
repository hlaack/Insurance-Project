package com.example.demo.services;

import com.example.demo.dtos.adjuster_dtos.AdjusterSummary;
import com.example.demo.dtos.claim_dtos.ClaimResponseDto;
import com.example.demo.dtos.claimant_dtos.ClaimantSummary;
import com.example.demo.entities.Adjuster;
import com.example.demo.entities.Claim;
import com.example.demo.entities.Claimant;
import com.example.demo.repositories.ClaimRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClaimService {

    private final ClaimRepository claimRepository;

    public ClaimResponseDto getClaimById(UUID id) {
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Claim not found: " + id));

        return toDto(claim);
    }

    private ClaimResponseDto toDto(Claim claim) {
        Adjuster a = claim.getAdjuster();
        AdjusterSummary adjuster = (a == null) ? null : (
                new AdjusterSummary(
                        a.getId(),
                        a.getFirstName(),
                        a.getLastName())
                );

        Claimant c = claim.getClaimant();
        ClaimantSummary claimant = new ClaimantSummary(
                c.getId(),
                c.getFirstName(),
                c.getLastName()
        );

        return new ClaimResponseDto(
                claim.getId(),
                claimant,
                adjuster,
                claim.getPolicyNumber(),
                claim.getCreatedAt(),
                claim.getUpdatedAt(),
                claim.getType(),
                claim.getAmount(),
                claim.getDescription(),
                claim.getStatus()
        );
    }

}
