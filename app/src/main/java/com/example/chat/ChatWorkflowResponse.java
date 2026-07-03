package com.example.chat;

import com.example.workflow.Workflow;
import com.example.workflow.WorkflowStatus;

public class ChatWorkflowResponse {
    private final Long workflowId;
    private final WorkflowStatus status;

    public ChatWorkflowResponse(Workflow workflow) {
        this.workflowId = workflow.getId();
        this.status = workflow.getStatus();
    }

    public Long getWorkflowId() {
        return workflowId;
    }

    public WorkflowStatus getStatus() {
        return status;
    }
}
