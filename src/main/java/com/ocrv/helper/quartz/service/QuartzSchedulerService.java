package com.ocrv.helper.quartz.service;

import com.ocrv.helper.quartz.api.SchedulerService;
import com.ocrv.helper.quartz.internal.ScheduledJobBuilder;
import com.ocrv.helper.quartz.api.TriggerCustomizer;
import com.ocrv.helper.quartz.exception.SchedulerOperationException;
import com.ocrv.helper.quartz.internal.QuartzScheduleExecutor;
import com.ocrv.helper.quartz.internal.ScheduleExecutor;
import com.ocrv.helper.quartz.internal.collision.CollisionResolver;
import com.ocrv.helper.quartz.internal.factory.JobDetailFactory;
import com.ocrv.helper.quartz.internal.factory.TriggerFactory;
import com.ocrv.helper.quartz.internal.model.SchedulerNamespace;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.quartz.Job;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;

import java.util.Date;

/**
 * Quartz scheduling service implementation for scheduling jobs.
 * This class provides the functionality for scheduling and unscheduling jobs
 * using Quartz API. It uses {@link SchedulerFactoryBean} for creating Quartz
 * scheduler instance and provide methods for scheduling jobs with custom
 * trigger and job data map. Automatic reshedule of jobs is also supported.
 *
 * @author vyacheslav vorobev
 */
@Slf4j
@RequiredArgsConstructor
public final class QuartzSchedulerService
        implements SchedulerService {

    private final Scheduler scheduler;

    private final ScheduleExecutor executor;

    private final SchedulerNamespace namespace;

    @Override
    public ScheduledJobBuilder schedule(Class<? extends Job> jobClass) {
        return new ScheduledJobBuilder(executor, jobClass);
    }

    @Override
    public boolean exists(String identity) {

        try {

            return scheduler.checkExists(
                    namespace.jobKey(identity)
            );

        } catch (SchedulerException ex) {
            throw new SchedulerOperationException(ex);
        }

    }

    @Override
    public boolean delete(String identity) {

        try {

            return scheduler.deleteJob(
                    namespace.jobKey(identity)
            );

        } catch (SchedulerException ex) {
            throw new SchedulerOperationException(ex);
        }

    }

    @Override
    public boolean trigger(String identity) {

        try {

            scheduler.triggerJob(
                    namespace.jobKey(identity)
            );

            return true;

        } catch (SchedulerException ex) {
            throw new SchedulerOperationException(ex);
        }

    }

    @Override
    public boolean pause(String identity) {

        try {

            scheduler.pauseJob(
                    namespace.jobKey(identity)
            );

            return true;

        } catch (SchedulerException ex) {
            throw new SchedulerOperationException(ex);
        }

    }

    @Override
    public boolean resume(String identity) {

        try {

            scheduler.resumeJob(
                    namespace.jobKey(identity)
            );

            return true;

        } catch (SchedulerException ex) {
            throw new SchedulerOperationException(ex);
        }

    }

}