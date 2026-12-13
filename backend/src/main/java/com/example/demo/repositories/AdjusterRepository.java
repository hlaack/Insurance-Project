package com.example.demo.repositories;

import com.example.demo.dtos.reports.AdjusterWorkload;
import com.example.demo.entities.Adjuster;
import com.example.demo.entities.Claim;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface AdjusterRepository extends JpaRepository<Adjuster, UUID> {

    Page<Adjuster> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            String firstName,
            String lastName,
            Pageable pageable
    );

    @Query("""
            select new com.example.demo.dtos.reports.AdjusterWorkload(a.id, a.firstName, a.lastName, count(c))
            from Adjuster a
            left join Claim c on c.adjuster = a and c.status in :openStatuses
            group by a.id, a.firstName, a.lastName
            order by count(c) asc
            """)
    List<AdjusterWorkload> adjusterWorkload(@Param("openStatuses") Collection<Claim.ClaimStatus> openStatuses);

}
