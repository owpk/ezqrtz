package com.ocrv.helper.quartz.management.api.rest.v1.dto;

import lombok.Builder;

@Builder
public record TriggerModifiedResult(
        String id,
        boolean success,
        String message) {
}
