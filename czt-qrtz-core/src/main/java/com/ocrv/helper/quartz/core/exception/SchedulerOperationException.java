package com.ocrv.helper.quartz.core.exception;

public final class SchedulerOperationException extends CztSchedulingException {

    public SchedulerOperationException(String msg) {
        super(msg);
    }

    public SchedulerOperationException(String message, Throwable cause) {
        super(message, cause);
    }

    public SchedulerOperationException(Throwable cause) {
        super(cause);
    }
}
