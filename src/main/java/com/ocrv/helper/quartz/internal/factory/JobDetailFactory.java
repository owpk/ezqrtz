package com.ocrv.helper.quartz.internal.factory;

import com.ocrv.helper.quartz.internal.model.ScheduleRequest;
import org.quartz.JobDataMap;
import org.quartz.JobDetail;
import org.springframework.stereotype.Component;

import static org.quartz.JobBuilder.newJob;

@Component
public record JobDetailFactory() {

    public JobDetail create(ScheduleRequest request) {

        var builder = newJob(request.jobClass())
                .withIdentity(request.identity(), request.jobGroup())
                .usingJobData(new JobDataMap(request.jobData().values()));

        if (request.description() != null) {
            builder.withDescription(request.description());
        }

        if (request.durable()) {
            builder.storeDurably();
        }

        if (request.requestRecovery()) {
            builder.requestRecovery();
        }

        return builder.build();
    }

}