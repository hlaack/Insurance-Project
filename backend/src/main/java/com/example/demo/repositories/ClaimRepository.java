package com.example.demo.repositories;

import com.example.demo.entities.Claim;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.UUID;

public interface ClaimRepository extends JpaRepository<Claim, UUID>, JpaSpecificationExecutor<Claim> {

    boolean existsByClaimant_Id(
            UUID claimantId
    );

    long countByAdjuster_IdAndStatusIn(
            UUID adjusterId,
            Collection<Claim.ClaimStatus> claimStatusCollection
    );

    @EntityGraph(attributePaths = {"claimant", "adjuster"})
    Page<Claim> findAll(Specification<Claim> spec, Pageable pageable);

}
