package com.ocrv.helper.quartz.internal.model;

public sealed interface TriggerDefinition
        permits
        CronTriggerDefinition,
        OnceTriggerDefinition,
        RepeatTriggerDefinition {
}