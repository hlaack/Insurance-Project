package com.example.demo.services;

import com.example.demo.dtos.adjuster_dtos.AdjusterSummary;
import com.example.demo.dtos.claim_dtos.ClaimCreateRequestDto;
import com.example.demo.dtos.claim_dtos.ClaimResponseDto;
import com.example.demo.dtos.claim_dtos.ClaimStatusUpdateRequestDto;
import com.example.demo.dtos.claim_dtos.ClaimUpdateRequestDto;
import com.example.demo.dtos.claimant_dtos.ClaimantSummary;
import com.example.demo.entities.Adjuster;
import com.example.demo.entities.Claim;
import com.example.demo.entities.Claimant;
import com.example.demo.exception.ClaimLockedException;
import com.example.demo.exception.ClaimNotReadyException;
import com.example.demo.exception.ClaimNotReadyException.ReadinessIssue;
import com.example.demo.exception.ClaimLockedException.AttemptedChanges;
import com.example.demo.exception.InvalidStatusTransitionException;
import com.example.demo.repositories.ClaimRepository;
import com.example.demo.repositories.ClaimantRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final ClaimantRepository claimantRepository;

    public ClaimResponseDto getClaimById(UUID id) {
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Claim not found: " + id));

        return toDto(claim);
    }

    @Transactional
    public ClaimResponseDto createClaim(ClaimCreateRequestDto request) {
        Claimant claimant = claimantRepository.findById(request.claimantId())
                .orElseThrow(() -> new EntityNotFoundException("Claimant not found: " + request.claimantId()));

        Claim claim = new Claim();

        claim.setClaimant(claimant);
        claim.setPolicyNumber(request.policyNumber().toUpperCase(Locale.ROOT));
        claim.setType(request.type());
        claim.setAmount(request.amount());

        if (request.description() == null || request.description().isBlank()) {
            claim.setDescription(null);
        }
        else {
            claim.setDescription(request.description().trim());
        }

        claim.setStatus(Claim.ClaimStatus.SUBMITTED);

        Claim saved = claimRepository.save(claim);
        return toDto(saved);
    }

    @Transactional
    public ClaimResponseDto updateClaim(UUID id, ClaimUpdateRequestDto request) {
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Claim not found: " + id));

        List<AttemptedChanges> attemptedChanges = checkAttemptedChanges(claim, request);

        if (!attemptedChanges.isEmpty() && !claim.getStatus().isEditable()) {
           throw new ClaimLockedException(claim.getStatus(), attemptedChanges);
        }

        if (request.policyNumber() != null) {
            claim.setPolicyNumber(request.policyNumber().toUpperCase(Locale.ROOT));
        }

        if (request.type() != null) {
            claim.setType(request.type());
        }

        if (request.amount() != null) {
            claim.setAmount(request.amount());
        }

        if (!(request.description() == null || request.description().isBlank())) {
            claim.setDescription(request.description().trim());
        }

        return toDto(claim);
    }

    @Transactional
    public ClaimResponseDto updateStatus(UUID id, ClaimStatusUpdateRequestDto request) {
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Claim not found: " + id));

        Claim.ClaimStatus current = claim.getStatus();
        Claim.ClaimStatus next = request.status();

        if (!current.canTransitionTo(next)) {
            throw new InvalidStatusTransitionException(current, next);
        }

        List<ReadinessIssue> issues = checkReadiness(claim, next);

        if (!issues.isEmpty()) {
            throw new ClaimNotReadyException(issues, next);
        }

        claim.setStatus(next);
        return toDto(claim);
    }

    // TODO: Filter based-search implementation, and MORE IMPORTANTLY: adding a method to assign an adjuster to a claim in here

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

    private List<ReadinessIssue> checkReadiness(Claim claim, Claim.ClaimStatus next) {
        List<ReadinessIssue> issues = new ArrayList<>();

        switch(next) {
            case IN_REVIEW -> {
                if (claim.getAdjuster() == null) {
                    issues.add(ReadinessIssue.ADJUSTER_REQUIRED);
                }

                if (claim.getDescription() == null) {
                    issues.add(ReadinessIssue.DESCRIPTION_REQUIRED);
                }
            }

            case APPROVED -> {
                if (claim.getAdjuster() == null) {
                    issues.add(ReadinessIssue.ADJUSTER_REQUIRED);
                }

                // TODO: DOCUMENTS_REQUIRED / DOCUMENTS_PENDING once AttachmentRepository is made
            }

            case SUBMITTED, DENIED, PAID -> {
                // As of now, there are no readiness rules that fit in here.
            }
        }

        return issues;
    }

    private List<AttemptedChanges> checkAttemptedChanges(Claim claim, ClaimUpdateRequestDto request) {
        List<AttemptedChanges> attemptedChanges = new ArrayList<>();

        if (request.policyNumber() != null
                &&
            !request.policyNumber().toUpperCase(Locale.ROOT).equals(claim.getPolicyNumber()))
        {
            attemptedChanges.add(AttemptedChanges.POLICY_NUMBER);
        }

        if (request.type() != null
                &&
            request.type() != claim.getType())
        {
            attemptedChanges.add(AttemptedChanges.TYPE);
        }

        if (request.amount() != null
                &&
            request.amount().compareTo(claim.getAmount()) != 0)
        {
            attemptedChanges.add(AttemptedChanges.AMOUNT);
        }

        return attemptedChanges;
    }

}
