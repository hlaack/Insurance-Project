package com.example.demo.exception;

import com.example.demo.entities.Claim;
import lombok.Getter;

import java.util.List;

@Getter
public class ClaimNotReadyException extends RuntimeException {

    public enum ReadinessIssue {
        ADJUSTER_REQUIRED,
        DESCRIPTION_REQUIRED,
        DOCUMENTS_REQUIRED,
        DOCUMENTS_PENDING
    }

    private final List<ReadinessIssue> issues;
    private final Claim.ClaimStatus transitionToStatus;

    public ClaimNotReadyException(
            List<ReadinessIssue> issues,
            Claim.ClaimStatus transitionToStatus) {
        super("Claim not ready to move to " + transitionToStatus);
        this.issues = List.copyOf(issues);
        this.transitionToStatus = transitionToStatus;
    }
}
