package com.netflix.conductor.core.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.netflix.conductor.common.run.Workflow;
import com.netflix.conductor.common.run.WorkflowSummary;
import com.netflix.conductor.dao.IndexDAO;
import com.netflix.conductor.model.WorkflowModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Component
public class WorkflowLoggerListener implements WorkflowStatusListener {

    private static final Logger log = LoggerFactory.getLogger(WorkflowLoggerListener.class);
    private final RestTemplate restTemplate = new RestTemplate();
    @Autowired
    private IndexDAO indexDAO;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private static final Duration TTL = Duration.ofDays(30); // 7-day retention

    @Value("${conductor.app.isLogToRedis:false}")
    private String isLogToRedis;

    @Value("${conductor.app.isLogToElastic:false}")
    private String isLogToElastic;

    @Value("${conductor.api.base-url:http://localhost:8080/api}")
    private String logDuration;

    @Override
    public void onWorkflowCompleted(WorkflowModel workflow) {
        //if (workflow.getStatus().isTerminal() && workflow.getStatus().equals(Workflow.WorkflowStatus.FAILED)) {
            persistFailedWorkflow(workflow);
        //}
    }

    private void persistFailedWorkflow(WorkflowModel workflow) {
        try {
            String key = "failed:" + workflow.getWorkflowId();
            String json = objectMapper.writeValueAsString(workflow);
            Boolean isLogToRedisFlag = Boolean.valueOf(isLogToRedis);
            Boolean isLogToElasticFlag = Boolean.valueOf(isLogToElastic);
            if(isLogToRedisFlag) {
                redisTemplate.opsForValue().set(key, json, TTL);
                log.warn("Logged failed workflow to Redis: {} (TTL set to {})", workflow.getWorkflowId(), TTL);
            }

            if(isLogToElasticFlag){
                try{

                    String uriWFSummary =  "http://localhost:8080/api/metadata/workflow/"+workflow.getWorkflowDefinition().getName();
                    WorkflowSummary wfSummary = new WorkflowSummary(workflow.toWorkflow());
                    //WorkflowSummary wfSummary =restTemplate.getForObject(uriWFSummary, WorkflowSummary.class);
                    if(wfSummary != null) indexDAO.indexWorkflow(wfSummary);
                    log.info("Logged failed workflow {} to Elasticsearch (TTL set to {})", workflow.getWorkflowId(), TTL);
                }catch (Exception err){
                    log.error("Failed to index workflow {} to Elasticsearch", workflow.getWorkflowId(), err);
                }
            }


        } catch (Exception e) {
            log.error("Failed to persist failed workflow {}", workflow.getWorkflowId(), e);
        }
    }


    @Override
    public void onWorkflowTerminated(WorkflowModel workflow) {
        if (workflow.getStatus().isTerminal() && workflow.getStatus().equals(Workflow.WorkflowStatus.TERMINATED)) {
            persistFailedWorkflow(workflow);
        }
    }
}