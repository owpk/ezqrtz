package com.ocrv.helper.quartz.service;

import org.quartz.Trigger;
import org.quartz.TriggerBuilder;

public interface TriggerCustomizer {
    void customize(TriggerBuilder<Trigger> triggerBuilder);
}
