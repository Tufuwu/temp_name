package com.example.workflow;

import java.time.LocalDateTime;

public class WorkflowStepResponse {
    private final Long id;
    private final int stepOrder;
    private final String name;
    private final StepStatus status;
    private final String input;
    private final String output;
    private final String errorMessage;
    private final LocalDateTime startedAt;
    private final LocalDateTime completedAt;

    public WorkflowStepResponse(WorkflowStep step) {
        this.id = step.getId();
        this.stepOrder = step.getStepOrder();
        this.name = step.getName();
        this.status = step.getStatus();
        this.input = step.getInput();
        this.output = step.getOutput();
        this.errorMessage = step.getErrorMessage();
        this.startedAt = step.getStartedAt();
        this.completedAt = step.getCompletedAt();
    }

    public Long getId() {
        return id;
    }

    public int getStepOrder() {
        return stepOrder;
    }

    public String getName() {
        return name;
    }

    public StepStatus getStatus() {
        return status;
    }

    public String getInput() {
        return input;
    }

    public String getOutput() {
        return output;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
}
