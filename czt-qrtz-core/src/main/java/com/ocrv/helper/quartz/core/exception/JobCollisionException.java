package com.ocrv.helper.quartz.core.exception;

public final class JobCollisionException extends CztSchedulingException {

    public JobCollisionException(String msg) {
        super(msg);
    }
}
