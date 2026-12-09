package com.example.demo;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Entity
@Table
@Setter
@Getter
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Setter(AccessLevel.NONE)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "claimant_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_claim_claimant")
    )
    private Claimant claimantId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "adjuster_id",
            nullable = true,
            foreignKey = @ForeignKey(name = "fk_claim_adjuster")
    )
    private Adjuster adjusterId;

    @Size(min = 8, max = 16, message = "Policy numbers must be between 8 and 16 characters.")
    @Column(name = "policy_number", nullable = false, length = 16)
    private String policyNumber;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // TODO: Add type column that is restricted to types that Property & Casualty insurance handle.

}
