package com.ocrv.helper.quartz.api;

import lombok.Builder;

import java.util.HashMap;
import java.util.Map;

@Builder(toBuilder = true)
public record JobDataBuilder(
        Map<String, Object> values
) {

    public JobDataBuilder() {
        this(new HashMap<>());
    }

    public JobDataBuilder put(String key, Object value) {
        values.put(key, value);
        return this;
    }
}