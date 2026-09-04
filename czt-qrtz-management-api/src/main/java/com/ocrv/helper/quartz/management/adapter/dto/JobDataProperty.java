package com.ocrv.helper.quartz.management.adapter.dto;

import lombok.Builder;

@Builder
public record JobDataProperty(
        KnownTypes type,
        String value) {
}
