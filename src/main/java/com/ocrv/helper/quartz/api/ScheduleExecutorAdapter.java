package com.ocrv.helper.quartz.api;

public interface ScheduleExecutorAdapter {

    boolean exists(String identity);

    boolean delete(String identity);

    boolean trigger(String identity);

    boolean pause(String identity);

    boolean resume(String identity);
}
