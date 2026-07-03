package com.example.workflow;

import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import com.example.chat.ChatRequest;
import com.example.chat.ChatService;

@Service
public class WorkflowWorker {
    private final WorkflowRepository workflowRepository;
    private final WorkflowStepRepository stepRepository;
    private final ChatService chatService;
    private final TransactionTemplate transactionTemplate;

    public WorkflowWorker(
            WorkflowRepository workflowRepository,
            WorkflowStepRepository stepRepository,
            ChatService chatService,
            TransactionTemplate transactionTemplate) {
        this.workflowRepository = workflowRepository;
        this.stepRepository = stepRepository;
        this.chatService = chatService;
        this.transactionTemplate = transactionTemplate;
    }

    public void process(Long workflowId) {
        try {
            startWorkflow(workflowId);
            runPythonAgentStep(workflowId);
            succeedWorkflow(workflowId);
        } catch (Exception ex) {
            failWorkflow(workflowId, ex.getMessage());
        }
    }

    public void startWorkflow(Long workflowId) {
        transactionTemplate.executeWithoutResult(status -> {
            Workflow workflow = requireWorkflow(workflowId);
            workflow.markRunning();
        });
    }

    public void runPythonAgentStep(Long workflowId) {
        ChatRequest request = transactionTemplate.execute(status -> {
            Workflow workflow = requireWorkflow(workflowId);
            WorkflowStep step = stepRepository.findFirstByWorkflow_IdOrderByStepOrderAsc(workflowId)
                    .orElseThrow(() -> new IllegalStateException("workflow step not found"));

            step.markRunning();

            ChatRequest nextRequest = new ChatRequest();
            nextRequest.setMessage(workflow.getMessage());
            nextRequest.setModel(workflow.getModel());
            return nextRequest;
        });

        String output = chatService.chat(request);

        transactionTemplate.executeWithoutResult(status -> {
            WorkflowStep step = stepRepository.findFirstByWorkflow_IdOrderByStepOrderAsc(workflowId)
                    .orElseThrow(() -> new IllegalStateException("workflow step not found"));
            step.markSucceeded(output);
        });
    }

    public void succeedWorkflow(Long workflowId) {
        transactionTemplate.executeWithoutResult(status -> {
            Workflow workflow = requireWorkflow(workflowId);
            workflow.markSucceeded();
        });
    }

    public void failWorkflow(Long workflowId, String errorMessage) {
        transactionTemplate.executeWithoutResult(status -> {
            Workflow workflow = workflowRepository.findById(workflowId).orElse(null);
            if (workflow == null) {
                return;
            }

            workflow.markFailed(errorMessage == null ? "Workflow failed" : errorMessage);
            stepRepository.findFirstByWorkflow_IdOrderByStepOrderAsc(workflowId)
                    .filter(step -> step.getStatus() == StepStatus.PENDING || step.getStatus() == StepStatus.RUNNING)
                    .ifPresent(step -> step.markFailed(workflow.getErrorMessage()));
        });
    }

    private Workflow requireWorkflow(Long workflowId) {
        return workflowRepository.findById(workflowId)
                .orElseThrow(() -> new IllegalStateException("workflow not found"));
    }
}
