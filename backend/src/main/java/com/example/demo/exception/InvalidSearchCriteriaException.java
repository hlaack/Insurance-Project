package com.example.demo.exception;

import lombok.Getter;

import java.util.List;

@Getter
public class InvalidSearchCriteriaException extends RuntimeException {

    public enum InvalidCriteria {
        MIN_AMOUNT_GREATER_THAN_MAX_AMOUNT,
        CREATED_FROM_AFTER_CREATED_TO,
        ADJUSTER_ID_WITH_UNASSIGNED,
        ADJUSTER_NAME_WITH_UNASSIGNED
    }

    private final List<InvalidCriteria> invalidCriteria;

    public InvalidSearchCriteriaException(List<InvalidCriteria> invalidCriteria) {
        super("Search criteria contained the following contradictions: " + invalidCriteria);
        this.invalidCriteria = List.copyOf(invalidCriteria);
    }
}
