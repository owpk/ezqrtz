package com.ocrv.helper.quartz.service;

import lombok.extern.slf4j.Slf4j;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.JobListener;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Slf4j
public class JobsListenerService implements JobListener {

    @Override
    public String getName() {
        return "JobsListenerService";
    }

    @Override
    public void jobToBeExecuted(JobExecutionContext context) {
        log.info("Job to be executed: {}", context.getJobDetail().getKey().getName());
    }

    @Override
    public void jobExecutionVetoed(JobExecutionContext context) {
        log.info("Job execution vetoed: {}", context.getJobDetail().getKey().getName());
    }

    @Override
    public void jobWasExecuted(JobExecutionContext context, JobExecutionException jobException) {
        var msg = Optional.ofNullable(jobException).map(ex ->
                " with exception: " + ex.getMessage()).orElse("");
        log.info("Job was executed: {}, {}", msg, context.getJobDetail().getKey().getName());
    }

}
