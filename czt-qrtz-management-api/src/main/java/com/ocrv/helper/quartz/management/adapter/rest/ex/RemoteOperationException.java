package com.ocrv.helper.quartz.management.adapter.rest.ex;

public class RemoteOperationException extends RuntimeException {

    public RemoteOperationException() {
    }

    public RemoteOperationException(String message) {
        super(message);
    }

    public RemoteOperationException(String message, Throwable cause) {
        super(message, cause);
    }

    public RemoteOperationException(Throwable cause) {
        super(cause);
    }
}
