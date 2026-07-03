package com.example.workflow;

import java.time.LocalDateTime;

import com.example.chat.ChatRequest;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "workflows")
public class Workflow {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String username;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(length = 128)
    private String model;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private WorkflowStatus status;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    protected Workflow() {
    }

    public Workflow(String username, ChatRequest request) {
        LocalDateTime now = LocalDateTime.now();
        this.username = username;
        this.message = request.getMessage();
        this.model = request.getModel();
        this.status = WorkflowStatus.PENDING;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public void markRunning() {
        this.status = WorkflowStatus.RUNNING;
        this.updatedAt = LocalDateTime.now();
    }

    public void markSucceeded() {
        LocalDateTime now = LocalDateTime.now();
        this.status = WorkflowStatus.SUCCEEDED;
        this.updatedAt = now;
        this.completedAt = now;
    }

    public void markFailed(String errorMessage) {
        LocalDateTime now = LocalDateTime.now();
        this.status = WorkflowStatus.FAILED;
        this.errorMessage = errorMessage;
        this.updatedAt = now;
        this.completedAt = now;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getMessage() {
        return message;
    }

    public String getModel() {
        return model;
    }

    public WorkflowStatus getStatus() {
        return status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
}
