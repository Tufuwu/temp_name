package com.example.workflow;

import java.time.LocalDateTime;
import java.util.List;

public class WorkflowResponse {
    private final Long id;
    private final String message;
    private final String model;
    private final WorkflowStatus status;
    private final String errorMessage;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private final LocalDateTime completedAt;
    private final List<WorkflowStepResponse> steps;

    public WorkflowResponse(Workflow workflow, List<WorkflowStep> steps) {
        this.id = workflow.getId();
        this.message = workflow.getMessage();
        this.model = workflow.getModel();
        this.status = workflow.getStatus();
        this.errorMessage = workflow.getErrorMessage();
        this.createdAt = workflow.getCreatedAt();
        this.updatedAt = workflow.getUpdatedAt();
        this.completedAt = workflow.getCompletedAt();
        this.steps = steps.stream()
                .map(WorkflowStepResponse::new)
                .toList();
    }

    public Long getId() {
        return id;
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

    public List<WorkflowStepResponse> getSteps() {
        return steps;
    }
}
