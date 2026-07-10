package com.ocrv.helper.quartz.internal.collision;

import com.ocrv.helper.quartz.internal.model.ScheduleRequest;
import lombok.RequiredArgsConstructor;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public final class CollisionResolver {

    private final Scheduler scheduler;

    public boolean resolve(ScheduleRequest request) throws SchedulerException {
        var jobKey = new JobKey(
                request.identity(),
                request.jobGroup()
        );

        if (!scheduler.checkExists(jobKey)) {
            return true;
        }

        return request.collisionStrategy()
                .handle(scheduler, jobKey);
    }

}