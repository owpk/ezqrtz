package com.ocrv.helper.quartz.internal.collision;

import com.ocrv.helper.quartz.api.CollisionStrategy;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;

@Slf4j
public final class ReplaceCollisionStrategy implements CollisionStrategy {

    @Override
    public boolean handle(
            Scheduler scheduler,
            JobKey jobKey
    ) throws SchedulerException {
        scheduler.deleteJob(jobKey);
        log.debug("Job '{}' was replaced", jobKey);
        return true;
    }

}