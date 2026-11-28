package com.ps043.monitoring.repository;

import com.ps043.monitoring.model.CropHealth;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CropHealthRepository
        extends JpaRepository<CropHealth, Long> {

    List<CropHealth>
    findByFieldIdOrderByEvaluatedAtDesc(String fieldId);

    Optional<CropHealth>
    findFirstByFieldIdOrderByEvaluatedAtDesc(String fieldId);
}