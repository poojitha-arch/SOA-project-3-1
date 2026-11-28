package com.ps043.irrigation.repository;

import com.ps043.irrigation.model.IrrigationLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IrrigationLogRepository
        extends JpaRepository<IrrigationLog, Long> {

    List<IrrigationLog>
    findByFieldIdOrderByTriggeredAtDesc(String fieldId);

    Optional<IrrigationLog>
    findFirstByFieldIdOrderByTriggeredAtDesc(String fieldId);
}