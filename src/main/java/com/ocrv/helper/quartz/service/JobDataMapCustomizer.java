package com.ocrv.helper.quartz.service;

import org.quartz.JobDataMap;

public interface JobDataMapCustomizer {
    void customize(JobDataMap jobDataMap);
}
