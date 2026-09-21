package com.ocrv.helper.quartz.core.utils;

import com.ocrv.helper.quartz.core.api.CztQuartzScheduleExecutor;
import com.ocrv.helper.quartz.core.model.ScheduleResult;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

@UtilityClass
@Slf4j
public final class QrtzUtils {

    public static void logScheduleResult(ScheduleResult result, CztQuartzScheduleExecutor executor) {
        log.info("Scheduler executor: {}, next fire time: {}, collision strategy: {}",
                executor.getClass().getSimpleName(),
                result.nextFireTime(),
                result.appliedStrategy());

    }
}