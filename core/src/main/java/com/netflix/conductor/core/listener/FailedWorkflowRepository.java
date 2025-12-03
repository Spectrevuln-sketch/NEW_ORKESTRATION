package com.netflix.conductor.core.listener;

import com.netflix.conductor.model.FailedWorkflow;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FailedWorkflowRepository extends JpaRepository<FailedWorkflow, String> {}