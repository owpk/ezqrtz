package com.ocrv.helper.quartz.internal.collision;

import com.ocrv.helper.quartz.api.CollisionStrategy;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobKey;
import org.quartz.Scheduler;

@Slf4j
public final class SkipCollisionStrategy implements CollisionStrategy {

    @Override
    public boolean handle(
            Scheduler scheduler,
            JobKey jobKey
    ) {
        log.debug("Job '{}' already exists. Scheduling skipped.", jobKey);
        return false;
    }

}