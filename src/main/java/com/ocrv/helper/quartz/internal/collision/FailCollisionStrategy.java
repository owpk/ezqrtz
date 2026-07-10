package com.ocrv.helper.quartz.internal.collision;

import com.ocrv.helper.quartz.api.CollisionStrategy;
import com.ocrv.helper.quartz.exception.JobCollisionException;
import org.quartz.JobKey;
import org.quartz.Scheduler;

public final class FailCollisionStrategy implements CollisionStrategy {

    @Override
    public boolean handle(
            Scheduler scheduler,
            JobKey jobKey
    ) {
        throw new JobCollisionException(
                "Job '%s' already exists".formatted(jobKey)
        );
    }

}