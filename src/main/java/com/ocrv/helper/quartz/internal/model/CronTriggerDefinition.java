package com.ocrv.helper.quartz.internal.model;

public record CronTriggerDefinition(
        String expression
) implements TriggerDefinition {
}