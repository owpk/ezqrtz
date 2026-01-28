package com.ocrv.helper.quartz.service;

import com.ocrv.helper.quartz.api.JobCollisionHandlingStrategy;
import com.ocrv.helper.quartz.api.JobDataMapCustomizer;
import com.ocrv.helper.quartz.api.SchedulerService;
import com.ocrv.helper.quartz.api.TriggerCustomizer;
import com.ocrv.helper.quartz.exception.JobCollisionException;
import com.ocrv.helper.quartz.exception.SchedulerOperationException;
import com.ocrv.helper.quartz.utils.ScheduleProps;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobKey;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;

import java.util.Date;
import java.util.Optional;
import java.util.function.Function;

import static org.quartz.JobBuilder.newJob;
import static org.quartz.TriggerBuilder.newTrigger;

/**
 * Quartz scheduling service implementation for scheduling jobs
 * This class provides the functionality for scheduling and unscheduling jobs
 * using Quartz API. It uses {@link SchedulerFactoryBean} for creating Quartz
 * scheduler instance and provide methods for scheduling jobs with custom
 * trigger and job data map. Automatic reshedule of jobs is also supported.
 *
 * @author vyacheslav vorobev
 */
@Slf4j
public abstract class QuartzSchedulerService implements SchedulerService {

    /**
     * Scheduler factory for quartz
     */
    @Getter
    protected final SchedulerFactoryBean schedulerFactoryBean;
    protected final String resourceJobGroup;
    protected final String resourceTriggerGroup;
    @Getter
    protected final Optional<String> triggerDescription;

    protected TriggerCustomizer<TriggerBuilder<Trigger>> triggerCustomizerEnhancer =
            applyTriggerCustomizerEnhancer(); // null by default

    protected JobDataMapCustomizer jobDataMapCustomizerEnhancer =
            applyJobDataMapEnhancer(); // null by default

    @Setter
    protected JobCollisionHandlingStrategy collisionHandlingStrategy = (scheduler, jobDetails) -> {
        throw new JobCollisionException("Job is already defined and will not be recreated or rewrited: " + jobDetails.toString());
    };

    @Setter
    protected TriggerCustomizer<TriggerBuilder<Trigger>> defaTriggerCustomizer;

    protected QuartzSchedulerService(SchedulerFactoryBean schedulerFactoryBean,
                                     String resourceJobGroup, String resourceTriggerGroup) {
        this(schedulerFactoryBean, null, resourceJobGroup, resourceTriggerGroup);
    }

    protected QuartzSchedulerService(String triggerDescription, SchedulerFactoryBean schedulerFactoryBean,
                                     String resourceJobGroup, String resourceTriggerGroup) {
        this(schedulerFactoryBean, triggerDescription, resourceJobGroup, resourceTriggerGroup);
    }

    /**
     * Create a new Quartz service
     *
     * @param schedulerFactoryBean scheduler factory for quartz
     * @param resourceJobGroup     job group for the job
     * @param resourceTriggerGroup trigger group for the trigger
     */
    protected QuartzSchedulerService(SchedulerFactoryBean schedulerFactoryBean,
                                     @Nullable String triggerDescription, String resourceJobGroup,
                                     String resourceTriggerGroup) {
        this.schedulerFactoryBean = schedulerFactoryBean;
        this.resourceJobGroup = resourceJobGroup;
        this.resourceTriggerGroup = resourceTriggerGroup;
        this.triggerDescription = Optional.ofNullable(triggerDescription);
    }

    /**
     * Delete job by identity
     *
     * @param id job key identity
     */
    @Override
    public void deleteJobByIdentity(String id) throws SchedulerOperationException {
        try {
            schedulerFactoryBean.getScheduler()
                    .deleteJob(getJobKeyByIdentity(id));
        } catch (SchedulerException e) {
            log.error(e.getMessage(), e);
            throw new SchedulerOperationException(e);
        }
    }

    @Override
    public void rescheduleJob(String triggerKeyIdentity, String jobKeyIdentity) {
        this.rescheduleJob(triggerKeyIdentity, jobKeyIdentity, null);
    }

    public void rescheduleJob(String triggerKeyIdentity,
                              String jobKeyIdentity,
                              @Nullable TriggerCustomizer<TriggerBuilder<Trigger>> triggerCustomizer) {
        try {
            var scheduler = schedulerFactoryBean.getScheduler();
            var jobKey = getJobKeyByIdentity(jobKeyIdentity);

            var triggerKey = new TriggerKey(
                    triggerKeyIdentity,
                    resourceTriggerGroup
            );

            if (!scheduler.checkExists(jobKey))
                return;

            if (!scheduler.checkExists(triggerKey))
                return;

            var oldTrigger = scheduler.getTrigger(triggerKey);

            @SuppressWarnings("unchecked")
            var triggerBuilder = (TriggerBuilder<Trigger>) oldTrigger.getTriggerBuilder()
                    .withIdentity(triggerKey);

            if (triggerCustomizer != null)
                triggerCustomizer.customize(k -> oldTrigger.getKey(), triggerBuilder);

            if (triggerCustomizerEnhancer != null)
                triggerCustomizerEnhancer.customize(k -> oldTrigger.getKey(), triggerBuilder);

            var newTrigger = triggerBuilder.build();

            Date nextFireTime = scheduler.rescheduleJob(triggerKey, newTrigger);
            log.info(getLogMsg(nextFireTime, jobKey));
        } catch (SchedulerException e) {
            log.error(e.getMessage(), e);
            throw new SchedulerOperationException(e);
        }
    }

    /**
     * Overridable to customize trigger if needed, but not required
     * Affects reschedule and schedule operations!
     */
    protected TriggerCustomizer<TriggerBuilder<Trigger>> applyTriggerCustomizerEnhancer() {
        return null;
    }

    /**
     * Overridable to customize job data map if needed, but not required
     * Affects only schedule operations!
     */
    protected JobDataMapCustomizer applyJobDataMapEnhancer() {
        return null;
    }

    /**
     * Get job key by identity
     *
     * @param id job key identity
     * @return job key
     */
    @Override
    public JobKey getJobKeyByIdentity(String id) {
        return new JobKey(id, resourceJobGroup);
    }

    /**
     * Schedule job by identity
     *
     * @param jobKeyIdentity job key identity
     * @param jobClass       job class
     */
    @Override
    public void scheduleJob(String triggerKeyIdentity,
                            String jobKeyIdentity,
                            Class<? extends Job> jobClass) {
        scheduleJob(triggerKeyIdentity, jobKeyIdentity, null, (i, c) -> c.startNow());
    }

    /**
     * Schedule job by identity
     *
     * @param jobKeyIdentity    job key identity
     * @param jobClass          job class
     * @param triggerCustomizer trigger customizer
     */
    public void scheduleJob(
            String triggerKeyIdentity,
            String jobKeyIdentity,
            Class<? extends Job> jobClass,
            TriggerCustomizer<TriggerBuilder<Trigger>> triggerCustomizer) {
        scheduleJob(triggerKeyIdentity, jobKeyIdentity, jobClass, null, triggerCustomizer);
    }

    /**
     * Schedule job by identity
     *
     * @param jobKeyIdentity       job key identity
     * @param jobClass             job class
     * @param jobDataMapCustomizer job data map customizer
     * @param triggerCustomizer    trigger customizer
     */
    public void scheduleJob(String triggerKeyIdentity,
                            String jobKeyIdentity,
                            Class<? extends Job> jobClass,
                            @Nullable JobDataMapCustomizer jobDataMapCustomizer,
                            @NonNull TriggerCustomizer<TriggerBuilder<Trigger>> triggerCustomizer) {
        this.scheduleJob(ScheduleProps.builder()
                .triggerKeyIdentity(triggerKeyIdentity)
                .jobKeyIdentity(jobKeyIdentity)
                .jobDataMapCustomizer(jobDataMapCustomizer)
                .triggerCustomizer(triggerCustomizer)
                .jobClass(jobClass)
                .build());
    }


    /**
     * Main method to schedule job
     */
    public void scheduleJob(ScheduleProps props) {
        var scheduler = schedulerFactoryBean.getScheduler();
        var jobKey = getJobKeyByIdentity(props.jobKeyIdentity());

        try {
            var jobDetails = scheduler.getJobDetail(jobKey);
            if (jobDetails != null) {
                var jcs = props.jobCollisionHandlingStrategy() == null ? collisionHandlingStrategy :
                        props.jobCollisionHandlingStrategy();
                jcs.handle(scheduler, jobDetails);
            }
        } catch (JobCollisionException e) {
            log.warn(e.getLocalizedMessage());
            return;
        } catch (SchedulerException e) {
            log.warn(e.getMessage(), e);
        }

        var jobData = new JobDataMap();

        if (props.jobDataMapCustomizer() != null)
            props.jobDataMapCustomizer().customize(jobData);

        if (jobDataMapCustomizerEnhancer != null)
            jobDataMapCustomizerEnhancer.customize(jobData);

        var jobDetail = newJob(props.jobClass())
                .ofType(props.jobClass())
                .withIdentity(jobKey)
                .setJobData(jobData)
                .requestRecovery()
                .build();

        Function<String, TriggerKey> triggerKeyMapper = triggerName -> new TriggerKey(triggerName,
                resourceTriggerGroup);

        var triggerBuilder = newTrigger()
                .withIdentity(props.triggerKeyIdentity(), resourceTriggerGroup);

        triggerDescription.ifPresent(triggerBuilder::withDescription);

        props.triggerCustomizer().customize(triggerKeyMapper, triggerBuilder);

        if (triggerCustomizerEnhancer != null)
            triggerCustomizerEnhancer.customize(triggerKeyMapper, triggerBuilder);

        var trigger = triggerBuilder.build();

        try {
            Date nextFireTime = scheduler.scheduleJob(jobDetail, trigger);
            log.info(getLogMsg(nextFireTime, jobKey));
        } catch (SchedulerException e) {
            log.error(e.getMessage(), e);
            throw new SchedulerOperationException(e);
        }
    }

    /**
     * Get log message
     *
     * @param nextFireTime next fire time
     * @param jobKey       job key
     * @return log message
     */
    private String getLogMsg(Date nextFireTime, JobKey jobKey) {
        return String.format("""
                Trigger created: %s
                    Current time: %s
                    Next fire time: %s
                """, jobKey, new Date(), nextFireTime);
    }
}
