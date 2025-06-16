package com.netflix.conductor.model;

import java.util.List;
//data model to cleanup workflow's tasks that have been completed
public class CleanupRequest {
    private List<String> statuses;
    private int limit = 1000;  // 0 means delete all
    private long timeToKeepMillis = 0;  // 0 means ignore time check

    public List<String> getStatuses() {
        return statuses;
    }

    public void setStatuses(List<String> statuses) {
        this.statuses = statuses;
    }

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    public long getTimeToKeepMillis() {
        return timeToKeepMillis;
    }

    public void setTimeToKeepMillis(long timeToKeepMillis) {
        this.timeToKeepMillis = timeToKeepMillis;
    }
}
