package com.ocrv.helper.quartz.service;

import com.ocrv.helper.quartz.dto.LockItem;
import org.quartz.Job;
import org.quartz.JobKey;

import java.util.List;

public interface SchedulerService {

    void scheduleJob(String jobKeyIdentity, String jobKeyType, Class<? extends Job> jobClass);

    void rescheduleJob(String jobKeyIdentity, String jobKeyType);

    // TODO: check app exception handling
    void deleteJobByIdentity(String id, String type);

    JobKey getJobKeyByIdentity(String id, String type);

    List<JobKey> getJobKeyByIdentity(List<LockItem> items);
}