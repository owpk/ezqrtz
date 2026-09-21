package com.ocrv.helper.quartz.management.api.rest.v1.client;

import com.ocrv.helper.quartz.management.api.model.TriggerFilter;
import com.ocrv.helper.quartz.management.api.rest.v1.InboundManagementAdapter;
import com.ocrv.helper.quartz.management.api.model.TriggerDef;

import java.util.List;

public interface SMRestClient extends InboundManagementAdapter {

    List<TriggerDef> listTriggers(TriggerFilter filter);
}
