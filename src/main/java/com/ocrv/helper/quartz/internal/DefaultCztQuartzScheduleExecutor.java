package com.ocrv.helper.quartz.internal;

import com.ocrv.helper.quartz.api.CollisionStrategy;
import com.ocrv.helper.quartz.api.CztQuartzScheduleExecutor;
import com.ocrv.helper.quartz.api.SchedulerInterceptor;
import com.ocrv.helper.quartz.exception.SchedulerOperationException;
import com.ocrv.helper.quartz.internal.model.CronTriggerDefinition;
import com.ocrv.helper.quartz.internal.model.OnceTriggerDefinition;
import com.ocrv.helper.quartz.internal.model.RepeatTriggerDefinition;
import com.ocrv.helper.quartz.internal.model.ScheduleRequest;
import com.ocrv.helper.quartz.internal.model.ScheduleResult;
import com.ocrv.helper.quartz.internal.model.SchedulerNamespace;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobDataMap;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.quartz.TriggerKey;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

import static org.quartz.CronScheduleBuilder.cronSchedule;
import static org.quartz.JobBuilder.newJob;
import static org.quartz.SimpleScheduleBuilder.simpleSchedule;
import static org.quartz.TriggerBuilder.newTrigger;

@Slf4j
public class DefaultCztQuartzScheduleExecutor implements CztQuartzScheduleExecutor {

    @Getter
    private final Scheduler scheduler;
    protected final List<SchedulerInterceptor> interceptors;
    protected final SchedulerNamespace namespace;

    public DefaultCztQuartzScheduleExecutor(Scheduler scheduler,
                                            List<SchedulerInterceptor> interceptors,
                                            SchedulerNamespace namespace) {
        this.namespace = namespace;
        this.scheduler = scheduler;
        this.interceptors = interceptors;
    }

    public DefaultCztQuartzScheduleExecutor(Scheduler scheduler,
                                            SchedulerNamespace namespace) {
        this(scheduler, List.of(), namespace);
    }

    public DefaultCztQuartzScheduleExecutor(Scheduler scheduler,
                                            String triggerGroup,
                                            String jobGroup) {
        this(scheduler, List.of(), SchedulerNamespace.builder()
                .triggerGroup(triggerGroup)
                .jobGroup(jobGroup)
                .build());
    }

    @Override
    public ScheduleResult schedule(ScheduleRequest request) {
        try {
            if (!resolveCollision(request.collisionStrategy(), request.jobIdentity())) {
                return ScheduleResult.builder().scheduled(false).build();
            }

            interceptors.forEach(it ->
                    it.beforeSchedule(request));

            var jobDetail = createJobDetails(request);
            var trigger = createTrigger(request);
            var nextFireTime = scheduler.scheduleJob(jobDetail, trigger);

            log.info("Job '{}' scheduled. Next fire time: {}", jobDetail.getKey(), nextFireTime);

            interceptors.forEach(it ->
                    it.afterSchedule(request,
                            LocalDate.ofInstant(nextFireTime.toInstant(), ZoneId.systemDefault())));

            return ScheduleResult.builder()
                    .scheduled(true)
                    .nextFireTime(nextFireTime == null ? null : nextFireTime.toInstant())
                    .build();
        } catch (SchedulerException ex) {
            log.error("Failed to schedule job: {}", ex.getMessage());
            throw new SchedulerOperationException("Failed to schedule job: " + ex.getMessage(), ex);
        }
    }

    @Override
    public ScheduleResult reschedule(ScheduleRequest request) {
        try {
            var triggerKey = namespace.triggerKey(request.triggerIdentity());
            var oldTrigger = scheduler.getTrigger(triggerKey);
            if (oldTrigger == null) {
                log.warn("Trigger '{}' does not exist. Skipping reschedule.", triggerKey);
                return ScheduleResult.builder().scheduled(false).build();
            }

            interceptors.forEach(it ->
                    it.beforeReschedule(request));

            var trigger = createTrigger(request);
            var nextFireTime = scheduler.rescheduleJob(
                    triggerKey,
                    trigger
            );

            interceptors.forEach(it ->
                    it.afterReschedule(request,
                            LocalDate.ofInstant(nextFireTime.toInstant(), ZoneId.systemDefault())));

            return ScheduleResult.builder()
                    .scheduled(true)
                    .nextFireTime(nextFireTime.toInstant())
                    .build();
        } catch (SchedulerException ex) {
            log.error("Failed to reschedule job: {}", ex.getMessage());
            throw new SchedulerOperationException("Failed to schedule job: " + ex.getMessage(), ex);
        }
    }

    @Override
    public boolean pauseJob(String identity) {
        return trySafe(() -> {
            scheduler.pauseJob(namespace.jobKey(identity));
            return true;
        }, _ -> false);
    }

    @Override
    public boolean pauseTrigger(String identity) {
        return trySafe(() -> {
            scheduler.pauseTrigger(namespace.triggerKey(identity));
            return true;
        }, _ -> false);
    }

    @Override
    public boolean resumeJob(String identity) {
        return trySafe(() -> {
            scheduler.resumeJob(namespace.jobKey(identity));
            return true;
        }, _ -> false);
    }

    @Override
    public boolean resumeTrigger(String identity) {
        return trySafe(() -> {
            scheduler.resumeTrigger(namespace.triggerKey(identity));
            return true;
        }, _ -> false);
    }

    @Override
    public boolean deleteJob(String identity) {
        return trySafe(() -> {
            return scheduler.deleteJob(namespace.jobKey(identity));
        }, _ -> false);
    }

    @Override
    public boolean jobExists(String identity) {
        return trySafe(() -> {
            return scheduler.checkExists(namespace.jobKey(identity));
        }, _ -> false);
    }

    @Override
    public boolean triggerExists(String identity) {
        return trySafe(() -> {
            return scheduler.checkExists(namespace.triggerKey(identity));
        }, _ -> false);
    }

    @Override
    public void pauseJob(String identity, Consumer<Exception> onError) {
        tryOr(() -> scheduler.pauseJob(namespace.jobKey(identity)), onError);
    }

    @Override
    public void pauseTrigger(String identity, Consumer<Exception> onError) {
        tryOr(() -> scheduler.pauseTrigger(namespace.triggerKey(identity)), onError);
    }

    @Override
    public void resumeJob(String identity, Consumer<Exception> onError) {
        tryOr(() -> scheduler.resumeJob(namespace.jobKey(identity)), onError);
    }

    @Override
    public void resumeTrigger(String identity, Consumer<Exception> onError) {
        tryOr(() -> scheduler.resumeTrigger(namespace.triggerKey(identity)), onError);
    }

    @Override
    public void deleteJob(String identity, Consumer<Exception> onError) {
        tryOr(() -> scheduler.deleteJob(namespace.jobKey(identity)), onError);
    }

    @Override
    public Optional<Trigger> getTrigger(String identity) {
        return trySafe(() -> {
            var trigger = scheduler.getTrigger(namespace.triggerKey(identity));
            return Optional.ofNullable(trigger);
        }, _ -> Optional.empty());
    }

    @Override
    public TriggerKey getTriggerKey(String identity) {
        return namespace.triggerKey(identity);
    }

    @Override
    public Optional<JobDetail> getJob(String identity) {
        return trySafe(() -> {
            var jobDetail = scheduler.getJobDetail(namespace.jobKey(identity));
            return Optional.ofNullable(jobDetail);
        }, _ -> Optional.empty());
    }

    @Override
    public JobKey getJobKey(String identity) {
        return namespace.jobKey(identity);
    }

    protected boolean resolveCollision(CollisionStrategy collisionStrategy, String jobIdentity) throws SchedulerException {
        var jobKey = namespace.jobKey(jobIdentity);

        if (!scheduler.checkExists(jobKey))
            return true;

        return collisionStrategy
                .handle(scheduler, jobKey);
    }

    public JobDetail createJobDetails(ScheduleRequest request) {

        var builder = newJob(request.jobClass())
                .withIdentity(namespace.jobKey(request.jobIdentity()))
                .usingJobData(new JobDataMap(request.jobData().values()));

        if (request.description() != null)
            builder.withDescription(request.description());

        if (request.durable())
            builder.storeDurably();

        if (request.requestRecovery())
            builder.requestRecovery();

        return builder.build();
    }

    public Trigger createTrigger(ScheduleRequest request) {
        var builder = newTrigger()
                .withIdentity(namespace.triggerKey(request.triggerIdentity()));
        if (Objects.nonNull(request.triggerCustomizer()))
            request.triggerCustomizer().accept(builder);

        if (Objects.nonNull(request.description()))
            builder.withDescription(request.description());

        switch (request.trigger()) {
            case CronTriggerDefinition cron -> builder.withSchedule(cronSchedule(cron.expression()));
            case OnceTriggerDefinition once -> builder.startAt(Date.from(once.instant()));
            case RepeatTriggerDefinition repeat -> builder.startNow()
                    .withSchedule(simpleSchedule()
                            .withIntervalInMilliseconds(repeat.interval().toMillis())
                            .withRepeatCount(repeat.repeatCount())
                    );
        }
        return builder.build();
    }

    private <T> T trySafe(CheckedCallable<T> callable, Function<Exception, T> onError) {
        try {
            return callable.call();
        } catch (Exception ex) {
            log.warn("Failed to execute callable: {}", ex.getMessage());
            return onError.apply(ex);
        }
    }

    private void tryOr(CheckedRunnable runnable, Consumer<Exception> onError) {
        try {
            runnable.run();
        } catch (Exception e) {
            onError.accept(e);
        }
    }

    interface CheckedCallable<T> {
        T call() throws Exception;
    }

    interface CheckedRunnable {
        void run() throws Exception;
    }

}