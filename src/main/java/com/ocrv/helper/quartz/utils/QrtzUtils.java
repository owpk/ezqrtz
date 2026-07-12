package com.ocrv.helper.quartz.utils;

import com.ocrv.helper.quartz.api.CztQuartzScheduleExecutor;
import com.ocrv.helper.quartz.internal.model.ScheduleResult;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

@UtilityClass
@Slf4j
public final class QrtzUtils {

    public static String getLockingId(String id, String type) {
        return id + "_" + type;
    }

    public static void logScheduleResult(ScheduleResult result, CztQuartzScheduleExecutor executor) {
        log.info("Scheduler executor: {}, scheduled: {}, next fire time: {}, collision strategy: {}",
                executor.getClass().getSimpleName(),
                result.scheduled(),
                result.nextFireTime(),
                result.appliedStrategy());

    }
}
