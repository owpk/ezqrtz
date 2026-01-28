package com.ocrv.helper.quartz.api;

import org.quartz.Job;
import org.quartz.JobKey;

/**
 * Service interface for scheduling and managing Quartz jobs using identity-based keys.
 *
 * @author vyacheslav.vorobev
 */
public interface SchedulerService {

    /**
     * Schedules a new job with the given identity and type.
     *
     * @param jobKeyIdentity the unique identity of the job
     * @param triggerKeyIdentity the unique identity of the trigger
     * @param jobClass       the Quartz {@link Job} implementation class to execute
     */
    void scheduleJob(String triggerKeyIdentity, String jobKeyIdentity, Class<? extends Job> jobClass);


    /**
     * Reschedules existing job
     *
     * @param jobKeyIdentity the unique identity of the job
     * @param triggerKeyIdentity the unique identity of the trigger
     */
    void rescheduleJob(String triggerKeyIdentity, String jobKeyIdentity);

    /**
     * Deletes an existing job identified by its identity and type.
     *
     * @param id   the job's identity
     */
    void deleteJobByIdentity(String id);

    /**
     * Constructs and returns the Quartz {@link JobKey} for a job with the given identity and type.
     *
     * @param id   the job's identity
     * @return the corresponding {@link JobKey}
     */
    JobKey getJobKeyByIdentity(String id);
}