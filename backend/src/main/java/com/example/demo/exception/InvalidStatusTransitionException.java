package com.example.demo.exception;

import com.example.demo.entities.Claim;
import lombok.Getter;

@Getter
public class InvalidStatusTransitionException extends RuntimeException {

    private final Claim.ClaimStatus originalStatus;
    private final Claim.ClaimStatus transitionToStatus;

    public InvalidStatusTransitionException(
            Claim.ClaimStatus originalStatus,
            Claim.ClaimStatus transitionToStatus) {
        super("Cannot change from status " + originalStatus + " to " + transitionToStatus);
        this.originalStatus = originalStatus;
        this.transitionToStatus = transitionToStatus;
    }
}
