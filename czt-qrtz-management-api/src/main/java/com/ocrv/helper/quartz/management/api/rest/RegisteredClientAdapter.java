package com.ocrv.helper.quartz.management.api.rest;

import com.ocrv.helper.quartz.management.api.rest.v1.client.SMRestClient;
import com.ocrv.helper.quartz.management.api.model.RemoteSchedulerProps;

public interface RegisteredClientAdapter extends SMRestClient {

    RemoteSchedulerProps props();
}
