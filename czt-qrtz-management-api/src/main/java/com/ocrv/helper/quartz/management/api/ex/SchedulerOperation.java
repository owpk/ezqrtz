package com.ocrv.helper.quartz.management.api.ex;

public final class SchedulerOperation extends CztSchedulerManagementException {

    public SchedulerOperation(String message) {
        super(message);
    }

    public SchedulerOperation(Throwable e) {
        super(e);
    }
}
