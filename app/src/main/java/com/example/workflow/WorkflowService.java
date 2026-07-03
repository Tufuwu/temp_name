package com.example.workflow;

import java.util.List;
import java.util.Optional;

import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.example.chat.ChatRequest;

@Service
public class WorkflowService {
    private final WorkflowRepository workflowRepository;
    private final WorkflowStepRepository stepRepository;
    private final ThreadPoolTaskExecutor workflowTaskExecutor;
    private final WorkflowWorker workflowWorker;
    private final TransactionTemplate transactionTemplate;

    public WorkflowService(
            WorkflowRepository workflowRepository,
            WorkflowStepRepository stepRepository,
            ThreadPoolTaskExecutor workflowTaskExecutor,
            WorkflowWorker workflowWorker,
            TransactionTemplate transactionTemplate) {
        this.workflowRepository = workflowRepository;
        this.stepRepository = stepRepository;
        this.workflowTaskExecutor = workflowTaskExecutor;
        this.workflowWorker = workflowWorker;
        this.transactionTemplate = transactionTemplate;
    }

    public Workflow createAndSubmit(String username, ChatRequest request) {
        Workflow workflow = transactionTemplate.execute(status -> createWorkflow(username, request));
        workflowTaskExecutor.execute(() -> workflowWorker.process(workflow.getId()));
        return workflow;
    }

    private Workflow createWorkflow(String username, ChatRequest request) {
        Workflow workflow = workflowRepository.save(new Workflow(username, request));
        stepRepository.save(new WorkflowStep(workflow, 1, "python-agent-chat", request.getMessage()));
        return workflow;
    }

    @Transactional(readOnly = true)
    public Optional<WorkflowResponse> findWorkflow(String username, Long workflowId) {
        return workflowRepository.findByIdAndUsername(workflowId, username)
                .map(workflow -> {
                    List<WorkflowStep> steps = stepRepository.findByWorkflow_IdOrderByStepOrderAsc(workflowId);
                    return new WorkflowResponse(workflow, steps);
                });
    }
}
