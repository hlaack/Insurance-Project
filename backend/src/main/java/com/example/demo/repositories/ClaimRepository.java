package com.example.demo.repositories;

import com.example.demo.dtos.reports.AdjusterWorkload;
import com.example.demo.dtos.reports.AgeingBucket;
import com.example.demo.dtos.reports.StatusSummary;
import com.example.demo.entities.Claim;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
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

    // @Queries

    @Query("""
            select new com.example.demo.dtos.reports.StatusSummary(c.status, count(c), sum(c.amount))
            from Claim c
            where c.createdAt >= :from and c.createdAt < :to
            group by c.status
            """)
    List<StatusSummary> summarizeByStatus(@Param("from") Instant from, @Param("to") Instant to);

    @Query(value = """
            select case
                        when c.created_at >= now() - interval '7 days' then '0-7 days'
                        when c.created_at >= now() - interval '30 days' then '8-30 days'
                        when c.created_at >= now() - interval '90 days' then '31-90 days'
                        else '90+ days'
                    end as bucket,
                    count(*) as claimCount
            from claim c
            where c.status in (:openStatuses)
            group by bucket
            """, nativeQuery = true)
    List<AgeingBucket> ageingOfOpenClaims(@Param("openStatuses") Collection<String> openStatuses);

}
