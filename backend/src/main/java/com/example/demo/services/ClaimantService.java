package com.example.demo.services;

import com.example.demo.dtos.ClaimantCreateRequestDto;
import com.example.demo.dtos.ClaimantResponseDto;
import com.example.demo.dtos.ClaimantUpdateRequestDto;
import com.example.demo.entities.Claimant;
import com.example.demo.repositories.ClaimantRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClaimantService {

    private final ClaimantRepository claimantRepository;

    public ClaimantResponseDto getClaimantById(UUID id) {
        Claimant claimant = claimantRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Claimant not found: " + id));

        return toDto(claimant);
    }

    @Transactional
    public ClaimantResponseDto createClaimant(ClaimantCreateRequestDto request) {
        Claimant claimant = new Claimant();
        claimant.setFirstName(request.firstName().trim());
        claimant.setLastName(request.lastName().trim());

        Claimant saved = claimantRepository.save(claimant);
        return toDto(saved);
    }

    public Page<ClaimantResponseDto> listAllClaimants(Pageable pageable) {
        return claimantRepository.findAll(pageable).map(this::toDto);
    }

    @Transactional
    public ClaimantResponseDto updateClaimant(UUID id, ClaimantUpdateRequestDto request) {
        if ((request.firstName() != null && request.firstName().isBlank())
                || (request.lastName() != null && request.lastName().isBlank())) {
            throw new IllegalArgumentException("Update request has a blank name");
            // TODO: Replace this with a custom exception, and then handle the custom exception in @RestControllerAdvice
        }

        Claimant claimant = claimantRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Claimant not found with id: " + id));

        if (request.firstName() != null) {
            claimant.setFirstName(request.firstName().trim());
        }

        if (request.lastName() != null) {
            claimant.setLastName(request.lastName().trim());
        }

        return toDto(claimant);
    }

    // TODO: Implement the other two repository methods here.

    private ClaimantResponseDto toDto(Claimant claimant) {
        return new ClaimantResponseDto(
                claimant.getId(),
                claimant.getFirstName(),
                claimant.getLastName()
        );
    }

}
