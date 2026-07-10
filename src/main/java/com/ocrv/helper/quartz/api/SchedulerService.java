package com.ocrv.helper.quartz.api;

import com.ocrv.helper.quartz.internal.ScheduledJobBuilder;
import org.quartz.Job;

public interface SchedulerService {

    ScheduledJobBuilder schedule(Class<? extends Job> jobClass);

    boolean exists(String identity);

    boolean delete(String identity);

    boolean trigger(String identity);

    boolean pause(String identity);

    boolean resume(String identity);
}