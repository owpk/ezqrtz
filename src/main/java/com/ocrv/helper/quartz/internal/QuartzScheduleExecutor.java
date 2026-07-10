package com.ocrv.helper.quartz.internal;

import com.ocrv.helper.quartz.internal.collision.CollisionResolver;
import com.ocrv.helper.quartz.exception.SchedulerOperationException;
import com.ocrv.helper.quartz.internal.factory.JobDetailFactory;
import com.ocrv.helper.quartz.internal.factory.TriggerFactory;
import com.ocrv.helper.quartz.internal.model.ScheduleRequest;
import com.ocrv.helper.quartz.internal.model.ScheduleResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public final class QuartzScheduleExecutor implements ScheduleExecutor {

    private final Scheduler scheduler;
    private final CollisionResolver collisionResolver;
    private final JobDetailFactory jobDetailFactory;
    private final TriggerFactory triggerFactory;

    @Override
    public ScheduleResult schedule(ScheduleRequest request) {
        try {
            if (!collisionResolver.resolve(request)) {
                return ScheduleResult.builder().scheduled(false).build();
            }

            var jobDetail = jobDetailFactory.create(request);
            var trigger = triggerFactory.create(request);
            var nextFireTime = scheduler.scheduleJob(jobDetail, trigger);

            log.info("Job '{}' scheduled. Next fire time: {}", jobDetail.getKey(), nextFireTime);

            return ScheduleResult.builder()
                    .scheduled(true)
                    .nextFireTime(nextFireTime == null ? null : nextFireTime.toInstant())
                    .build();
        } catch (SchedulerException ex) {
            throw new SchedulerOperationException(ex);
        }
    }
}