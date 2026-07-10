package com.ocrv.helper.quartz.internal.model;

import com.ocrv.helper.quartz.api.JobDataBuilder;
import com.ocrv.helper.quartz.api.CollisionStrategy;
import lombok.Builder;
import org.quartz.Job;
import org.quartz.JobBuilder;
import org.quartz.TriggerBuilder;

import java.util.function.Consumer;

@Builder(toBuilder = true)
public record ScheduleRequest(

        Class<? extends Job> jobClass,

        String identity,

        String description,

        String jobGroup,

        String triggerGroup,

        boolean durable,

        boolean requestRecovery,

        CollisionStrategy collisionStrategy,

        JobDataBuilder jobData,

        Consumer<JobBuilder> jobCustomizer,

        Consumer<TriggerBuilder<?>> triggerCustomizer,

        TriggerDefinition trigger

) {
}