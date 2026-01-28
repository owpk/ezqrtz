package com.ocrv.helper.quartz.exception;

public class JobCollisionException extends RuntimeException {

    public JobCollisionException(String msg) {
        super(msg);
    }
}
