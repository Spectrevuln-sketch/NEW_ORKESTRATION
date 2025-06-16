package com.netflix.conductor.core.utils;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.netflix.conductor.common.metadata.workflow.WorkflowDef;
import com.netflix.conductor.common.run.Workflow;
import com.netflix.conductor.common.run.WorkflowSummary;
import com.netflix.conductor.core.execution.WorkflowExecutorOps;
import com.netflix.conductor.dao.ExecutionDAO;
import com.netflix.conductor.dao.MetadataDAO;
import com.netflix.conductor.dao.QueueDAO;
import com.netflix.conductor.model.WorkflowModel;
import com.netflix.conductor.service.ExecutionService;
import com.netflix.conductor.service.MetadataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Component
public class WorkflowCleaner {
    private static final Logger logger = LoggerFactory.getLogger(WorkflowCleaner.class);
    private final RestTemplate restTemplate = new RestTemplate();

    @Autowired
    MetadataDAO metadataDAO;
    @Autowired
    QueueDAO queueDAO;

    @Autowired ExecutionDAO executionDAO;
    @Autowired protected MetadataService metadataService;

    @Autowired protected ExecutionService workflowExecutionService;

    @Autowired
    WorkflowExecutorOps workflowExecutorOps;

    @Value("${conductor.api.base-url:http://localhost:8080/api}")
    private String conductorApiBaseUrl;

    public void cleanWorkflows(List<String> statuses, int limit, long timeToKeepMillis) {
        try {
            String joinedStatuses = statuses.stream()
                    .map(status -> "status:" + status)
                    .collect(Collectors.joining(" OR "));


            //
            fetchAllWorkflows();

            int fetchSize = (limit == 0) ? 5000 : limit;
            String searchUrl = String.format("%s/workflow/search?query=%s&sort=endTime:ASC&size=%d",
                    conductorApiBaseUrl, joinedStatuses, fetchSize);

            ResponseEntity<Map> response = restTemplate.getForEntity(searchUrl, Map.class);
            List<Map<String, Object>> workflows = (List<Map<String, Object>>) response.getBody().get("results");

            if (workflows == null || workflows.isEmpty()) {
                logger.info("No workflows found for deletion.");
                return;
            }

            long now = System.currentTimeMillis();
            int deleted = 0;

            for (Map<String, Object> wf : workflows) {
                String id = (String) wf.get("workflowId");
                Long endTime = (Long) wf.get("endTime");

                boolean isOldEnough = (timeToKeepMillis == 0) || (endTime != null && (now - endTime) >= timeToKeepMillis);

                if (isOldEnough) {
                    try {
                        restTemplate.delete(conductorApiBaseUrl + "/workflow/" + id + "/remove");
                        logger.info("Deleted workflow: " + id);
                        deleted++;
                        if (limit > 0 && deleted >= limit) break;
                    } catch (Exception e) {
                        logger.error("Failed to delete workflow " + id + ": " + e.getMessage());
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Cleanup job failed: " + e.getMessage());
        }
    }


    public void fetchAllWorkflows() {

//        List<String> workflows =
//                metadataService.getWorkflowDefs().stream()
//                        .map(WorkflowDef::getName)
//                        .collect(Collectors.toList());
        List<WorkflowDef> workflowDefs =
                metadataService.getWorkflowDefsLatestVersions().stream()
                        .collect(Collectors.toList());
        ObjectMapper obm = new ObjectMapper();
        for (WorkflowDef wfDef : workflowDefs) {
            String uriWFSummary =  "http://localhost:8080/api/metadata/workflow/"+wfDef.getName();

            try{
                WorkflowSummary wfSummary =restTemplate.getForObject(uriWFSummary, WorkflowSummary.class);
                //Workflow wfHstory =restTemplate.getForObject(uriWFSummary, Workflow.class);
                if(wfDef.getName().equalsIgnoreCase("workflow_general_non_energi")){
                    //if(wfSummary.getWorkflowId() != null){
                        logger.info("WorkflowId: "+wfSummary.getWorkflowId()+" & Latest Version: "+wfDef.getVersion());
                    List<String> listWF = workflowExecutorOps.getWorkflows(wfDef.getName(),Integer.valueOf(wfDef.getVersion()), Long.valueOf(0), Long.valueOf(999999) );
                    WorkflowModel wm = executionDAO.getWorkflow(wfSummary.getWorkflowId());
                        //String strWfHistory = obm.writerWithDefaultPrettyPrinter().writeValueAsString(wfHstory);
                        //logger.info(strWfHistory);
                        //}
                }
            }catch (Exception err){
                logger.error(err.getMessage());
            }

        }
        queueDAO.queuesDetail().keySet().forEach(queueDAO::flush);
    }
}

