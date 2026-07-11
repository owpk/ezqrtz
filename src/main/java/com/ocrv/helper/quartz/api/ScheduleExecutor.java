package com.ocrv.helper.quartz.api;

import com.ocrv.helper.quartz.internal.model.ScheduleResult;

public interface ScheduleExecutor<T> {

    ScheduleResult schedule(T request);

    ScheduleResult reschedule(T request);
}
