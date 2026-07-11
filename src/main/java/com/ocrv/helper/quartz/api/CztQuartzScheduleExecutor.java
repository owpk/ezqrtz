package com.ocrv.helper.quartz.api;

import com.ocrv.helper.quartz.internal.model.ScheduleRequest;
import com.ocrv.helper.quartz.internal.model.SchedulerNamespace;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.Trigger;
import org.quartz.TriggerKey;

import java.util.Optional;
import java.util.function.Consumer;

public interface CztQuartzScheduleExecutor extends ScheduleExecutor<ScheduleRequest> {

    Scheduler getScheduler();

    boolean pauseJob(String identity);

    boolean pauseTrigger(String identity);

    boolean resumeJob(String identity);

    boolean resumeTrigger(String identity);

    boolean deleteJob(String identity);

    boolean jobExists(String identity);

    boolean triggerExists(String identity);

    void pauseJob(String identity, Consumer<Exception> onError);

    void pauseTrigger(String identity, Consumer<Exception> onError);

    void resumeJob(String identity, Consumer<Exception> onError);

    void resumeTrigger(String identity, Consumer<Exception> onError);

    void deleteJob(String identity, Consumer<Exception> onError);

    Optional<Trigger> getTrigger(String identity);

    TriggerKey getTriggerKey(String identity);

    Optional<JobDetail> getJob(String identity);

    JobKey getJobKey(String identity);
}
