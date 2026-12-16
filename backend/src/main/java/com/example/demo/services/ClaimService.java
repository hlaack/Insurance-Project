package com.example.demo.services;

import com.example.demo.dtos.adjuster_dtos.AdjusterSummary;
import com.example.demo.dtos.claim_dtos.*;
import com.example.demo.dtos.claimant_dtos.ClaimantSummary;
import com.example.demo.entities.Adjuster;
import com.example.demo.entities.Claim;
import com.example.demo.entities.Claimant;
import com.example.demo.exception.ClaimLockedException;
import com.example.demo.exception.ClaimNotReadyException;
import com.example.demo.exception.ClaimNotReadyException.ReadinessIssue;
import com.example.demo.exception.ClaimLockedException.AttemptedChanges;
import com.example.demo.exception.InvalidSearchCriteriaException;
import com.example.demo.exception.InvalidSearchCriteriaException.InvalidCriteria;
import com.example.demo.exception.InvalidStatusTransitionException;
import com.example.demo.repositories.AdjusterRepository;
import com.example.demo.repositories.ClaimRepository;
import com.example.demo.repositories.ClaimantRepository;
import com.example.demo.search_criteria.ClaimSearchCriteria;
import com.example.demo.specifications.ClaimSpecifications;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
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
    private final AdjusterRepository adjusterRepository;

    // Fetches a Claim by its UUID.
    // Throws a 404 Error if it doesn't exist.
    public ClaimResponseDto getClaimById(UUID id) {
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Claim not found: " + id));

        return toDto(claim);
    }

    // Creates a Claim from CreateRequestDto.
    // Ensures Claimant exists before continuing (throws 404 if not).
    @Transactional
    public ClaimResponseDto createClaim(ClaimCreateRequestDto request) {
        Claimant claimant = claimantRepository.findById(request.claimantId())
                .orElseThrow(() -> new EntityNotFoundException("Claimant not found: " + request.claimantId()));

        Claim claim = new Claim();

        claim.setClaimant(claimant);
        // NOTE: PolicyNumber is not normalized automatically, and must be set this way every time.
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

    // Updates a Claim for the following possible fields:
    //     PolicyNumber, Claim Type, Amount, and Description
    // Ensures Claim exists (throws 404), and ensures the Claim's status is
    // in an editable phase (see Claim.ClaimStatus enum).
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

    // Updates a Claim's Status only if the new Status is a possible
    // transition from the original (throwing 409 error if not), while
    // ensuring that the Claim is ready for the specific Status change
    // (throwing 409 error if not).
    // Ensures Claim exists before continuing (throwing 400 error).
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

    // Assigns an Adjuster to a Claim, ensuring that both the Claim
    // and Adjuster exists (400 Errors), and that the Claim's current
    // Status is editable (see Claim.ClaimStatus enum) (409 error).
    @Transactional
    public ClaimResponseDto assignAdjuster(UUID claimId, ClaimAssignAdjusterRequestDto request) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new EntityNotFoundException("Claim not found: " + claimId));

        if (!claim.getStatus().isEditable()) {
            throw new ClaimLockedException(claim.getStatus(), List.of(AttemptedChanges.ADJUSTER));
        }

        Adjuster adjuster = adjusterRepository.findById(request.adjusterId())
                .orElseThrow(() -> new EntityNotFoundException("Adjuster not found: " + request.adjusterId()));

        claim.setAdjuster(adjuster);
        return toDto(claim);
    }

    // Executes a filter-based search upon all Claims based upon
    // a constructed Specification.
    // Ensures that the search criteria are not contradictory (which
    // would silently return an empty page).
    public Page<ClaimResponseDto> searchClaims(ClaimSearchCriteria criteria, Pageable pageable) {
        List<InvalidCriteria> invalidCriteria = checkInvalidSearchCriteria(criteria);

        if (!invalidCriteria.isEmpty()) {
            throw new InvalidSearchCriteriaException(invalidCriteria);
        }

        Specification<Claim> spec = buildSpecification(criteria);

        return claimRepository.findAll(spec, pageable).map(this::toDto);
    }

    // Creates a ClaimResponse DTO from a Claim object.
    private ClaimResponseDto toDto(Claim claim) {
        // Adjuster's ternary operator exists because a Claim is never
        // created with an assigned Adjuster, but toDto is called within
        // assignAdjuster (above).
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

    // Constructs a List for error reporting based upon how a Claim's
    // Status affects the applied business rules.
    private List<ReadinessIssue> checkReadiness(Claim claim, Claim.ClaimStatus next) {
        List<ReadinessIssue> issues = new ArrayList<>();

        switch(next) {
            case IN_REVIEW -> {
                // If a Claim has no assigned Adjuster, it cannot be in review.
                if (claim.getAdjuster() == null) {
                    issues.add(ReadinessIssue.ADJUSTER_REQUIRED);
                }

                // If a Claim has no description, it cannot be in review.
                if (claim.getDescription() == null) {
                    issues.add(ReadinessIssue.DESCRIPTION_REQUIRED);
                }
            }

            case APPROVED -> {
                // If a Claim has no Adjuster (if the Adjuster was removed),
                // then it cannot be approved.
                if (claim.getAdjuster() == null) {
                    issues.add(ReadinessIssue.ADJUSTER_REQUIRED);
                }

                // If a Claim has no documents, or the documents are pending,
                // it cannot be approved.
                // TODO: DOCUMENTS_REQUIRED / DOCUMENTS_PENDING once AttachmentRepository is made
            }

            case SUBMITTED, DENIED, PAID -> {
                // As of now, there are no readiness rules that fit in here.
            }
        }

        return issues;
    }

    // Constructs a list of the attempted changes being made to a
    // Claim for error reporting. Specifically used with ClaimLockedException.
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

    // Checks for the possible contradictions that can be input
    // when creating a specification from the given filters.
    // Returns a list used by InvalidSearchCriteriaException.
    private List<InvalidCriteria> checkInvalidSearchCriteria(ClaimSearchCriteria criteria) {
        List<InvalidCriteria> invalidCriteria = new ArrayList<>();

        // If the minimum amount is greater than the maximum amount. (MIN > MAX)
        if (
                criteria.minAmount() != null && criteria.maxAmount() != null
                        && criteria.minAmount().compareTo(criteria.maxAmount()) > 0
        ) {
            invalidCriteria.add(InvalidCriteria.MIN_AMOUNT_GREATER_THAN_MAX_AMOUNT);
        }

        // If the created from date is after the created to date.
        // (Point in past is later than specified point in future).
        if (
                criteria.createdFrom() != null && criteria.createdTo() != null
                        && criteria.createdFrom().isAfter(criteria.createdTo())
        ) {
            invalidCriteria.add(InvalidCriteria.CREATED_FROM_AFTER_CREATED_TO);
        }

        // If the unassigned Claim filter is active when an Adjuster ID is given.
        if (criteria.adjusterId() != null && Boolean.TRUE.equals(criteria.unassigned())) {
            invalidCriteria.add(InvalidCriteria.ADJUSTER_ID_WITH_UNASSIGNED);
        }

        // If the unassigned Claim filter is active when an Adjuster Name is given.
        if (
                criteria.adjusterName() != null && !criteria.adjusterName().isBlank()
                        && Boolean.TRUE.equals(criteria.unassigned())
        ) {
            invalidCriteria.add(InvalidCriteria.ADJUSTER_NAME_WITH_UNASSIGNED);
        }

        return invalidCriteria;
    }

    // Creates a Specification from all of the optional filters.
    // Can be found in ClaimSpecifications.
    // Used by searchClaims to create a Page of the matching Claims.
    private Specification<Claim> buildSpecification(ClaimSearchCriteria criteria) {
        List<Specification<Claim>> specs = new ArrayList<>();

        if (criteria.statuses() != null && !criteria.statuses().isEmpty()) {
            specs.add(ClaimSpecifications.hasStatusIn(criteria.statuses()));
        }

        if (criteria.types() != null && !criteria.types().isEmpty()) {
            specs.add(ClaimSpecifications.hasTypeIn(criteria.types()));
        }

        if (criteria.claimantId() != null) {
            specs.add(ClaimSpecifications.forClaimantId(criteria.claimantId()));
        }

        if (criteria.adjusterId() != null) {
            specs.add(ClaimSpecifications.assignedTo(criteria.adjusterId()));
        }

        if (criteria.claimantName() != null && !criteria.claimantName().isBlank()) {
            specs.add(ClaimSpecifications.claimantNameContains(criteria.claimantName()));
        }

        if (criteria.adjusterName() != null && !criteria.adjusterName().isBlank()) {
            specs.add(ClaimSpecifications.adjusterNameContains(criteria.adjusterName()));
        }

        if (criteria.policyNumber() != null && !criteria.policyNumber().isBlank()) {
            specs.add(ClaimSpecifications.hasPolicyNumber(criteria.policyNumber().toUpperCase(Locale.ROOT)));
        }

        if (criteria.minAmount() != null) {
            specs.add(ClaimSpecifications.amountAtLeast(criteria.minAmount()));
        }

        if (criteria.maxAmount() != null) {
            specs.add(ClaimSpecifications.amountAtMost(criteria.maxAmount()));
        }

        if (criteria.createdFrom() != null) {
            specs.add(ClaimSpecifications.createdOnOrAfter(criteria.createdFrom()
                    .atStartOfDay(ZoneOffset.UTC).toInstant()));
        }

        if (criteria.createdTo() != null) {
            specs.add(ClaimSpecifications.createdBefore(criteria.createdTo()
                    .plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant()));
        }

        Instant now = Instant.now();
        if (criteria.olderThanDays() != null) {
            specs.add(ClaimSpecifications.createdBefore(now.minus(criteria.olderThanDays(), ChronoUnit.DAYS)));
        }

        if (criteria.inactiveDays() != null) {
            specs.add(ClaimSpecifications.updatedBefore(now.minus(criteria.inactiveDays(), ChronoUnit.DAYS)));
        }

        // Use TRUE/FALSE.equals() to protect against comparison to null.
        if (Boolean.TRUE.equals(criteria.unassigned())) {
            specs.add(ClaimSpecifications.unassigned());
        }

        if (Boolean.FALSE.equals(criteria.unassigned())) {
            specs.add(ClaimSpecifications.assigned());
        }

        if (criteria.description() != null && !criteria.description().isBlank()) {
            specs.add(ClaimSpecifications.descriptionContains(criteria.description()));
        }

        return Specification.allOf(specs);

    }

}
