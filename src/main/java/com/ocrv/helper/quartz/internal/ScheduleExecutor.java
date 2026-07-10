package com.ocrv.helper.quartz.internal;

import com.ocrv.helper.quartz.internal.model.ScheduleRequest;
import com.ocrv.helper.quartz.internal.model.ScheduleResult;

public interface ScheduleExecutor {
    ScheduleResult schedule(ScheduleRequest request);
}
