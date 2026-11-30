package com.fitai.fitai.repository;

import com.fitai.fitai.model.FitnessProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FitnessProfileRepository extends JpaRepository<FitnessProfile,Integer> {
   Optional<FitnessProfile> findByUserId(Integer userId);
   Optional<FitnessProfile> findByUserUsername(String username);
}