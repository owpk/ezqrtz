package com.ocrv.helper.quartz.management.adapter;

import com.ocrv.helper.quartz.management.model.JobDef;

import java.util.List;
import java.util.Map;

public record JobInfoRegist(
        List<JobDef<Map<String, Class<?>>>> registeredJobs
) {
}
