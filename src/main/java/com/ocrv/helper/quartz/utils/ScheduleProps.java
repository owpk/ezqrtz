package com.ocrv.helper.quartz.utils;

import com.ocrv.helper.quartz.api.JobCollisionHandlingStrategy;
import com.ocrv.helper.quartz.api.JobDataMapCustomizer;
import com.ocrv.helper.quartz.api.TriggerCustomizer;
import lombok.Builder;
import lombok.NonNull;
import org.quartz.Job;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;

/**
 * @param triggerKeyIdentity           trigger key identity
 * @param jobKeyIdentity               job key identity
 * @param jobClass                     job class
 * @param jobCollisionHandlingStrategy job collision strategy
 * @param jobDataMapCustomizer         job data map customizer
 * @param triggerCustomizer            trigger customizer
 */
@Builder
public record ScheduleProps(
        @NonNull String triggerKeyIdentity,
        @NonNull String jobKeyIdentity,
        @NonNull Class<? extends Job> jobClass,
        JobCollisionHandlingStrategy jobCollisionHandlingStrategy,
        JobDataMapCustomizer jobDataMapCustomizer,
        @NonNull TriggerCustomizer<TriggerBuilder<Trigger>> triggerCustomizer
) {
}