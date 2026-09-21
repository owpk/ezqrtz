package com.ocrv.helper.quartz.management.api.ex;

public final class AdapterNotFound extends CztSchedulerManagementException {

    public AdapterNotFound(String adapterId) {
        super("Adapter with id '" + adapterId + "' not found");
    }
}
