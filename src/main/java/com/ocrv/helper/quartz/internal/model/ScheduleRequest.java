package com.ocrv.helper.quartz.internal.model;

import com.ocrv.helper.quartz.api.JobDataBuilder;
import com.ocrv.helper.quartz.api.CollisionStrategy;
import com.ocrv.helper.quartz.internal.collision.CollisionStrategies;
import lombok.Builder;
import org.jspecify.annotations.Nullable;
import org.quartz.Job;
import org.quartz.JobBuilder;
import org.quartz.TriggerBuilder;

import java.util.Objects;
import java.util.function.Consumer;

@Builder(toBuilder = true)
public record ScheduleRequest(
        Class<? extends Job> jobClass,
        String jobIdentity,
        String triggerIdentity,
        @Nullable String description,
        boolean durable,
        boolean requestRecovery,
        CollisionStrategy collisionStrategy,
        JobDataBuilder jobData,
        Consumer<JobBuilder> jobCustomizer,
        Consumer<TriggerBuilder<?>> triggerCustomizer,
        TriggerDefinition trigger
) {

    public ScheduleRequest {
        if (Objects.isNull(jobClass))
            throw new IllegalStateException("Job class should not be null");
        if (Objects.isNull(jobIdentity) || Objects.isNull(triggerIdentity))
            throw new IllegalStateException("Job identity or trigger identity should not be null");
        if (Objects.isNull(collisionStrategy))
            collisionStrategy = CollisionStrategies.SKIP;
        if (Objects.isNull(jobData))
            jobData = new JobDataBuilder();
        if (Objects.isNull(jobCustomizer))
            jobCustomizer = _ -> {
            };
        if (Objects.isNull(triggerCustomizer))
            triggerCustomizer = _ -> {
            };
    }
}