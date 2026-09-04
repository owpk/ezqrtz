package com.ocrv.helper.quartz.management.ex;

public final class SchedulerOperationException extends CztSchedulerManagementException {

    public SchedulerOperationException(String message) {
        super(message);
    }

    public SchedulerOperationException(Throwable e) {
        super(e);
    }
}
