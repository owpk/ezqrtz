package com.ocrv.helper.quartz.management.api.rest;

import com.ocrv.helper.quartz.management.api.ex.AdapterNotFound;
import com.ocrv.helper.quartz.management.api.model.RemoteSchedulerProps;
import com.ocrv.helper.quartz.management.api.rest.v1.InboundManagementAdapter;
import org.jspecify.annotations.NullMarked;

import java.util.List;

@NullMarked
public interface RemoteSchedulerRegistry {
    void registerManager(InboundManagementAdapter adapter);

    List<InboundManagementAdapter> list();

    InboundManagementAdapter find(String id) throws AdapterNotFound;

    InboundManagementAdapter remove(String id) throws AdapterNotFound;
}
