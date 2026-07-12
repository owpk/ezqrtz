package com.ocrv.helper.quartz.api;

import org.quartz.JobKey;
import org.quartz.TriggerKey;

public interface QuartzTriggerNamesapce {
    TriggerKey triggerKey(String identity);
    JobKey jobKey(String identity);
}
