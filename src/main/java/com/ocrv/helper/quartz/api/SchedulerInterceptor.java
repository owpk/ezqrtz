package com.ocrv.helper.quartz.api;

import com.ocrv.helper.quartz.internal.model.ScheduleRequest;

import java.time.LocalDate;

public interface SchedulerInterceptor {

    default void beforeSchedule(ScheduleRequest request) {}

    default void afterSchedule(ScheduleRequest request, LocalDate nextFireTime) {}

    default void beforeReschedule(ScheduleRequest request) {}

    default void afterReschedule(ScheduleRequest request, LocalDate nextFireTime) {}
}