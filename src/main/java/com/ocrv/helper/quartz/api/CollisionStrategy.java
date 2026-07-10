package com.ocrv.helper.quartz.api;

import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;

public interface CollisionStrategy {

    boolean handle(
            Scheduler scheduler,
            JobKey jobKey
    ) throws SchedulerException;

}