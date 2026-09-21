package com.ocrv.helper.quartz.management.api.ex;

public final class JobNotFound extends CztSchedulerManagementException {
    public JobNotFound(String jobId) {
        super("Job not found: " + jobId);
    }
}
