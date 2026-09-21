package com.ocrv.helper.quartz.management.api;

import com.ocrv.helper.quartz.management.api.ex.JobNotFound;
import com.ocrv.helper.quartz.management.api.model.JobDef;
import com.ocrv.helper.quartz.management.api.model.Result;
import org.jspecify.annotations.NullMarked;

import java.util.List;
import java.util.Map;

@NullMarked
public interface JobQueryService {

    List<JobDef<Map<String, Class<?>>>> listJobs();

    JobDef<Map<String, Class<?>>> getJobDefinition(String id) throws JobNotFound;

    Result<JobDef<Map<String, Object>>> getJob(String id);
}