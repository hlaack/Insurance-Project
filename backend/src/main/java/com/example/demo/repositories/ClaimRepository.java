package com.example.demo.repositories;

import com.example.demo.entities.Claim;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.UUID;

public interface ClaimRepository extends JpaRepository<Claim, UUID>, JpaSpecificationExecutor<Claim> {

    Page<Claim> findByClaimant_Id(
            UUID claimantId,
            Pageable pageable
    );

    Page<Claim> findByAdjuster_Id(
            UUID adjusterId,
            Pageable pageable
    );

    Page<Claim> findByAdjuster_IdAndStatus(
            UUID adjusterId,
            Claim.ClaimStatus status,
            Pageable pageable
    );

    Page<Claim> findByAdjusterIsNull(
            Pageable pageable
    );

    Page<Claim> findByAdjusterIsNullAndStatus (
            Claim.ClaimStatus status,
            Pageable pageable
    );

    Page<Claim> findByClaimant_FirstNameContainingIgnoreCaseOrClaimant_LastNameContainingIgnoreCase(
            String firstName,
            String lastName,
            Pageable pageable
    );

    Page<Claim> findByAdjuster_FirstNameContainingIgnoreCaseOrAdjuster_LastNameContainingIgnoreCase(
            String firstName,
            String lastName,
            Pageable pageable
    );

    Page<Claim> findByPolicyNumber(
            String policyNumber,
            Pageable pageable
    );

    Page<Claim> findByType(
            Claim.ClaimType type,
            Pageable pageable
    );

    Page<Claim> findByStatus(
            Claim.ClaimStatus status,
            Pageable pageable
    );

    Page<Claim> findByStatusIn(
            Collection<Claim.ClaimStatus> claimStatusCollection,
            Pageable pageable
    );

    Page<Claim> findByClaimant_IdAndStatusIn(
            UUID claimantId,
            Collection<Claim.ClaimStatus> claimStatusCollection,
            Pageable pageable
    );

    boolean existsByClaimant_Id(
            UUID claimantId
    );

    long countByAdjuster_IdAndStatusIn(
            UUID adjusterId,
            Collection<Claim.ClaimStatus> claimStatusCollection
    );

    Page<Claim> findByStatusInAndCreatedAtBefore(
            Collection<Claim.ClaimStatus> claimStatusCollection,
            Instant cutoff,
            Pageable pageable
    );

    Page<Claim> findByAmountGreaterThanEqual(
            BigDecimal amount,
            Pageable pageable
    );

}
