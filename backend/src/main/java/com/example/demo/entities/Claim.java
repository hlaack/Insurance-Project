package com.example.demo.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "claim")
@Audited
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
    private Claimant claimant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "adjuster_id",
            nullable = true,
            foreignKey = @ForeignKey(name = "fk_claim_adjuster")
    )
    private Adjuster adjuster;

    @Size(min = 8, max = 16, message = "Policy numbers must be between 8 and 16 characters.")
    @Column(name = "policy_number", nullable = false, length = 16)
    private String policyNumber;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // NOTE: Using enums and EnumType for DBs is not advised, since changing
    // the values can destroy DB data. I know I'm not going to change them,
    // so I'm using an enum. A better implementation would use a LUT.

    // Only declaring this in here because it is only used by the Claim entity.
    public enum ClaimType {
        PERSONAL_AUTO,
        HOMEOWNERS,
        RENTERS,
        COMMERCIAL_PROPERTY,
        GENERAL_LIABILITY,
        COMMERCIAL_AUTO,
        WORKERS_COMPENSATION
    }

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 30)
    private ClaimType type;

    @Column(precision = 19, scale = 4, nullable = false)
    private BigDecimal amount;

    // Specify a setter implementation for BigDecimal to ensure strict scaling.
    public void setAmount(BigDecimal newAmount) {
        this.amount = newAmount != null ? newAmount.setScale(4, RoundingMode.HALF_EVEN) : null;
    }

    @NotAudited
    @Column(columnDefinition = "TEXT")
    private String description;

    // For the same reason as above, declaring this enum here.
    public enum ClaimStatus {
        SUBMITTED,
        IN_REVIEW,
        APPROVED,
        DENIED,
        PAID;

        public boolean canTransitionTo(ClaimStatus next) {
            return switch (this) {
                case SUBMITTED -> next == IN_REVIEW;
                case IN_REVIEW -> next == APPROVED || next == DENIED;
                case APPROVED -> next == PAID;
                case DENIED, PAID -> false;
            };
        }

        public boolean isEditable() {
            return switch (this) {
                case SUBMITTED, IN_REVIEW -> true;
                case DENIED, APPROVED, PAID -> false;
            };
        }
    }

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private ClaimStatus status;

}