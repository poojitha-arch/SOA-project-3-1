package com.ps043.irrigation.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "irrigation_log")
public class IrrigationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fieldId;

    @Column(nullable = false)
    private String action;

    @Column(length = 500)
    private String reason;

    @Column(nullable = false)
    private LocalDateTime triggeredAt;

    public IrrigationLog() {
    }

    public IrrigationLog(
            String fieldId,
            String action,
            String reason) {

        this.fieldId = fieldId;
        this.action = action;
        this.reason = reason;
        this.triggeredAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getFieldId() {
        return fieldId;
    }

    public void setFieldId(String fieldId) {
        this.fieldId = fieldId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getTriggeredAt() {
        return triggeredAt;
    }

    public void setTriggeredAt(LocalDateTime triggeredAt) {
        this.triggeredAt = triggeredAt;
    }
}