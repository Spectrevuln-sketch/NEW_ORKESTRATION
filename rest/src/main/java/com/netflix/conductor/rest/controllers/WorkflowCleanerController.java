package com.netflix.conductor.rest.controllers;

import com.netflix.conductor.core.utils.WorkflowCleaner;
import com.netflix.conductor.model.CleanupRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class WorkflowCleanerController {

    private final WorkflowCleaner cleaner;

    public WorkflowCleanerController(WorkflowCleaner cleaner) {
        this.cleaner = cleaner;
    }

    @PostMapping("/cleanup")
    public ResponseEntity<String> runCleanup(@RequestBody CleanupRequest request) {
        if (request.getStatuses() == null || request.getStatuses().isEmpty()) {
            return ResponseEntity.badRequest().body("At least one status is required.");
        }

        new Thread(() -> cleaner.cleanWorkflows(
                request.getStatuses(),
                request.getLimit(),
                request.getTimeToKeepMillis()
        )).start();

        return ResponseEntity.ok("Cleanup job started in background.");
    }
}

