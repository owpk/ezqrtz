package com.ocrv.helper.quartz.management.api;

import com.ocrv.helper.quartz.management.api.ex.AdapterNotFound;
import com.ocrv.helper.quartz.management.api.model.RemoteSchedulerProps;
import org.jspecify.annotations.NullMarked;

import java.util.List;

@NullMarked
public interface RemoteSchedulerRegistry {
    RegisteredClientAdapter registerManager(RemoteSchedulerProps props);

    List<RegisteredClientAdapter> list();

    RegisteredClientAdapter find(String id) throws AdapterNotFound;

    RegisteredClientAdapter remove(String id) throws AdapterNotFound;
}
