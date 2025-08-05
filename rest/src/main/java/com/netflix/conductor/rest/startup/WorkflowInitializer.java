/*
 * Copyright 2025 Conductor Authors.
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with
 * the License. You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on
 * an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations under the License.
 */
package com.netflix.conductor.rest.startup;

import java.io.InputStream;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.netflix.conductor.common.metadata.tasks.TaskDef;
import com.netflix.conductor.common.metadata.workflow.WorkflowDef;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class WorkflowInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger(WorkflowInitializer.class);

    @Value("${workflowInitializer:true}")
    private boolean workflowInitializer;

    @Value("classpath:./prerequisites/workflows.json")
    private Resource workflows;

    @Value("classpath:./prerequisites/tasks.json")
    private Resource tasks;

    @Value("${server.port:8080}")
    private int port;

    private final RestTemplate restTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public WorkflowInitializer(RestTemplateBuilder restTemplateBuilder) {
        this.restTemplate = restTemplateBuilder.build();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void setupWorkflowInitializer() {
        try {
            if (workflowInitializer) {
                LOGGER.info("Loading Workflow");

                // Step 1: Import Task Definitions
                InputStream tasksStream = tasks.getInputStream();

                List<TaskDef> taskDefs =
                        objectMapper.readValue(tasksStream, new TypeReference<List<TaskDef>>() {});
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                HttpEntity<List<TaskDef>> taskRequest = new HttpEntity<>(taskDefs, headers);

                ResponseEntity<String> taskResponse =
                        restTemplate.exchange(
                                "http://localhost:8080/api/metadata/taskdefs",
                                HttpMethod.POST,
                                taskRequest,
                                String.class);
                LOGGER.info("Task definitions response: {}", taskResponse.getStatusCode());

                // Step 2: Import Workflow Definitions
                InputStream workflowStream = workflows.getInputStream();

                List<WorkflowDef> workflowDefs =
                        objectMapper.readValue(
                                workflowStream, new TypeReference<List<WorkflowDef>>() {});
                HttpEntity<List<WorkflowDef>> workflowRequest =
                        new HttpEntity<>(workflowDefs, headers);

                ResponseEntity<String> workflowResponse =
                        restTemplate.exchange(
                                "http://localhost:8080/api/metadata/workflow",
                                HttpMethod.PUT,
                                workflowRequest,
                                String.class);
                LOGGER.info("Workflow definitions response: {}", workflowResponse.getStatusCode());

                WorkflowDef wf = getWorkflow("workflow_general_non_energi", 4);
                LOGGER.info("Workflow :" + wf.getName() + " loaded on startup");
            }
        } catch (Exception e) {
            LOGGER.error("Error initializing workflowInitializer", e);
        }
    }

    public WorkflowDef getWorkflow(String name, Integer version) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromHttpUrl(url("/api/metadata/workflow") + "/" + name);

        if (version != null) {
            builder.queryParam("version", version);
        }

        String uri = builder.toUriString();

        return restTemplate.getForObject(uri, WorkflowDef.class);
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }
}
