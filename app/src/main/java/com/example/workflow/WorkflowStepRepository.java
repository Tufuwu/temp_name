package com.example.workflow;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkflowStepRepository extends JpaRepository<WorkflowStep, Long> {
    List<WorkflowStep> findByWorkflow_IdOrderByStepOrderAsc(Long workflowId);

    Optional<WorkflowStep> findFirstByWorkflow_IdOrderByStepOrderAsc(Long workflowId);
}
