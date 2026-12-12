package com.example.demo.services;

import com.example.demo.dtos.claimant_dtos.ClaimantCreateRequestDto;
import com.example.demo.dtos.claimant_dtos.ClaimantResponseDto;
import com.example.demo.dtos.claimant_dtos.ClaimantUpdateRequestDto;
import com.example.demo.entities.Claimant;
import com.example.demo.exception.BlankOrNullParameterException;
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
            // throw new IllegalArgumentException("Update request has a blank name");
            throw new BlankOrNullParameterException("Update request has a blank name");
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

    public Page<ClaimantResponseDto> searchClaimantsByName(String name, Pageable pageable) {
        if (name == null || name.isBlank()) {
            return claimantRepository.findAll(pageable).map(this::toDto);
        }

        String trimmed_name = name.trim();

        return claimantRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                trimmed_name, trimmed_name, pageable).map(this::toDto);
    }

    private ClaimantResponseDto toDto(Claimant claimant) {
        return new ClaimantResponseDto(
                claimant.getId(),
                claimant.getFirstName(),
                claimant.getLastName()
        );
    }

}
