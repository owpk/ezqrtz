package com.ocrv.helper.quartz.management.api.rest.ex;

public sealed class CztSchedulerManagementException extends RuntimeException
        permits
        AdapterNotFoundException,
        SchedulerOperationException,
        JobNotFound {

    public CztSchedulerManagementException(String message) {
        super(message);
    }

    public CztSchedulerManagementException(Throwable e) {
        super(e);
    }
}
