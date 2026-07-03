package com.example.workflow;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkflowRepository extends JpaRepository<Workflow, Long> {
    Optional<Workflow> findByIdAndUsername(Long id, String username);
}
