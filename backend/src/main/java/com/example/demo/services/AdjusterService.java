package com.example.demo.services;

import com.example.demo.dtos.adjuster_dtos.AdjusterCreateRequestDto;
import com.example.demo.dtos.adjuster_dtos.AdjusterResponseDto;
import com.example.demo.dtos.adjuster_dtos.AdjusterUpdateRequestDto;
import com.example.demo.entities.Adjuster;
import com.example.demo.exception.BlankOrNullParameterException;
import com.example.demo.repositories.AdjusterRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdjusterService {

    private final AdjusterRepository adjusterRepository;

    public AdjusterResponseDto getAdjusterById(UUID id) {
        Adjuster adjuster = adjusterRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Adjuster not found: " + id));

        return toDto(adjuster);
    }

    @Transactional
    public AdjusterResponseDto createAdjuster(AdjusterCreateRequestDto request) {
        Adjuster adjuster = new Adjuster();
        adjuster.setFirstName(request.firstName().trim());
        adjuster.setLastName(request.lastName().trim());

        Adjuster saved = adjusterRepository.save(adjuster);
        return toDto(saved);
    }

    public Page<AdjusterResponseDto> listAllAdjusters(Pageable pageable) {
        return adjusterRepository.findAll(pageable).map(this::toDto);
    }

    @Transactional
    public AdjusterResponseDto updateAdjuster(UUID id, AdjusterUpdateRequestDto request) {
        if ((request.firstName() != null && request.firstName().isBlank())
                || (request.lastName() != null && request.lastName().isBlank())) {
            throw new BlankOrNullParameterException("Update request has a blank name");
        }

        Adjuster adjuster = adjusterRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Adjuster not found with id: " + id));

        if (request.firstName() != null) {
            adjuster.setFirstName(request.firstName().trim());
        }

        if (request.lastName() != null) {
            adjuster.setLastName(request.lastName().trim());
        }

        return toDto(adjuster);
    }

    public Page<AdjusterResponseDto> searchAdjustersByName(String name, Pageable pageable) {
        if (name == null || name.isBlank()) {
            return adjusterRepository.findAll(pageable).map(this::toDto);
        }

        String trimmed_name = name.trim();

        return adjusterRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                trimmed_name, trimmed_name, pageable).map(this::toDto);
    }

    private AdjusterResponseDto toDto(Adjuster adjuster) {
        return new AdjusterResponseDto(
                adjuster.getId(),
                adjuster.getFirstName(),
                adjuster.getLastName()
        );
    }

    /* TODO: I want to add functionality eventually for searching up all adjusters who
        have a certain claim attached to them, and so forth */
}
