package com.ocrv.helper.quartz.internal.model;

import com.ocrv.helper.quartz.api.CollisionStrategy;
import lombok.Builder;

import java.time.Instant;

@Builder
public record ScheduleResult(
        boolean scheduled,
        Instant nextFireTime,
        CollisionStrategy appliedStrategy
) {
}