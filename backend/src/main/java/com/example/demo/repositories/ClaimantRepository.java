package com.example.demo.repositories;

import com.example.demo.entities.Claimant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ClaimantRepository extends JpaRepository<Claimant, UUID> {

    List<Claimant> findByFirstNameContainingIgnoreCase(String firstName);

    List<Claimant> findByLastNameContainingIgnoreCase(String lastName);

}
