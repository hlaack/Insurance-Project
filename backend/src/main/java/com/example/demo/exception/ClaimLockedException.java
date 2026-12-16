package com.example.demo.exception;

import com.example.demo.entities.Claim;
import lombok.Getter;

import java.util.List;

@Getter
public class ClaimLockedException extends RuntimeException {

    public enum AttemptedChanges {
        POLICY_NUMBER,
        TYPE,
        AMOUNT,
        ADJUSTER
    }

    private final List<AttemptedChanges> attemptedChanges;
    private final Claim.ClaimStatus currentStatus;

    public ClaimLockedException(
            Claim.ClaimStatus currentStatus,
            List<AttemptedChanges> attemptedChanges) {
        super("Claim is " + currentStatus + "; the following can no longer be changed: " + attemptedChanges);
        this.attemptedChanges = List.copyOf(attemptedChanges);
        this.currentStatus = currentStatus;
    }
}
