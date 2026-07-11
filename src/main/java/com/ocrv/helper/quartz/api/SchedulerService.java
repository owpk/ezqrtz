package com.ocrv.helper.quartz.api;

public interface SchedulerService<T, R> {

    void setNamespace(T namespace);

    T getNamespace();

    ScheduleExecutor<R> executor();
}