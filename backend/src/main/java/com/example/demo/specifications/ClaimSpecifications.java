package com.example.demo.specifications;

import com.example.demo.entities.Adjuster;
import com.example.demo.entities.Claim;
import com.example.demo.entities.Claimant;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.Locale;
import java.util.UUID;

public final class ClaimSpecifications {

    private ClaimSpecifications() {}

    public static Specification<Claim> claimantNameContains(String term) {
        String pattern = "%" + escapeLike(term.trim().toLowerCase(Locale.ROOT)) + "%";

        return (root, query, cb) -> {
            Join<Claim, Claimant> claimant = root.join("claimant", JoinType.LEFT);

            Predicate firstNameMatches = cb.like(cb.lower(claimant.get("firstName")), pattern, '\\');
            Predicate lastNameMatches = cb.like(cb.lower(claimant.get("lastName")), pattern, '\\');

            return cb.or(firstNameMatches, lastNameMatches);
        };
    }

    public static Specification<Claim> adjusterNameContains(String term) {
        String pattern = "%" + escapeLike(term.trim().toLowerCase(Locale.ROOT)) + "%";

        return (root, query, cb) -> {
            Join<Claim, Adjuster> adjuster = root.join("adjuster", JoinType.LEFT);

            Predicate firstNameMatches = cb.like(cb.lower(adjuster.get("firstName")), pattern, '\\');
            Predicate lastNameMatches = cb.like(cb.lower(adjuster.get("lastName")), pattern, '\\');

            return cb.or(firstNameMatches, lastNameMatches);
        };
    }

    public static Specification<Claim> hasStatusIn(Collection<Claim.ClaimStatus> claimStatusCollection) {
        return (root, query, cb) ->
                root.get("status").in(claimStatusCollection);
    }

    public static Specification<Claim> hasTypeIn(Collection<Claim.ClaimType> claimTypeCollection) {
        return (root, query, cb) ->
                root.get("type").in(claimTypeCollection);
    }

    public static Specification<Claim> forClaimantId(UUID id) {
        return (root, query, cb) ->
                cb.equal(root.get("claimant").get("id"), id);
    }

    public static Specification<Claim> assignedTo(UUID id) {
        return (root, query, cb) ->
                cb.equal(root.get("adjuster").get("id"), id);
    }

    public static Specification<Claim> hasPolicyNumber(String policyNumber) {
        return (root, query, cb) ->
                cb.equal(root.get("policyNumber"), policyNumber);
    }

    public static Specification<Claim> amountAtLeast(BigDecimal minimumAmount) {
        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get("amount"), minimumAmount);
    }

    public static Specification<Claim> amountAtMost(BigDecimal maximumAmount) {
        return (root, query, cb) ->
                cb.lessThanOrEqualTo(root.get("amount"), maximumAmount);
    }

    public static Specification<Claim> createdOnOrAfter(Instant instant) {
        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get("createdAt"), instant);
    }

    public static Specification<Claim> createdBefore(Instant instant) {
        return (root, query, cb) ->
                cb.lessThan(root.get("createdAt"), instant);
    }

    // TODO: in the Service, implement olderThanDays using createdBefore, just calculating the passed in instant in advance.

    public static Specification<Claim> updatedBefore(Instant instant) {
        return (root, query, cb) ->
                cb.lessThan(root.get("updatedAt"), instant);
    }

    public static Specification<Claim> assigned() {
        return (root, query, cb) ->
                cb.isNotNull(root.get("adjuster"));
    }

    public static Specification<Claim> unassigned() {
        return (root, query, cb) ->
                cb.isNull(root.get("adjuster"));
    }

    public static Specification<Claim> descriptionContains(String term) {
        String pattern = "%" + escapeLike(term.trim().toLowerCase(Locale.ROOT)) + "%";

        return (root, query, cb) ->
                cb.like(cb.lower(root.get("description")), pattern, '\\');
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

}
