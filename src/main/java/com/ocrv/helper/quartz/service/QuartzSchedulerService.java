package com.ocrv.helper.quartz.service;

import com.ocrv.helper.quartz.dto.LockItem;
import com.ocrv.helper.quartz.utils.CurrentUser;
import com.ocrv.helper.validation.CztRuntimeException;
import com.ocrv.helper.validation.dto.Messages;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;

import java.util.Date;
import java.util.List;

import static com.ocrv.helper.quartz.enums.JobDataMapConstants.ID;
import static com.ocrv.helper.quartz.enums.JobDataMapConstants.LOGIN;
import static com.ocrv.helper.quartz.enums.JobDataMapConstants.TYPE;
import static org.quartz.JobBuilder.newJob;
import static org.quartz.TriggerBuilder.newTrigger;

/**
 * Поддерживает Transactional
 */
@Slf4j
public abstract class QuartzSchedulerService implements SchedulerService {

    @Getter
    protected final SchedulerFactoryBean schedulerFactoryBean;
    private final String resourceJobGroup;
    private final String resourceTriggerGroup;

    protected QuartzSchedulerService(SchedulerFactoryBean schedulerFactoryBean,
                                     String resourceJobGroup, String resourceTriggerGroup) {
        this.schedulerFactoryBean = schedulerFactoryBean;
        this.resourceJobGroup = resourceJobGroup;
        this.resourceTriggerGroup = resourceTriggerGroup;
    }

    @Override
    public void scheduleJob(String jobKeyIdentity, String jobKeyType, Class<? extends Job> jobClass) {
        scheduleJob(jobKeyIdentity, jobKeyType, jobClass, null, null);
    }

    public void scheduleJob(String jobKeyIdentity, String jobKeyType, Class<? extends Job> jobClass, JobDataMapCustomizer jobDataMapCustomizer) {
        scheduleJob(jobKeyIdentity, jobKeyType, jobClass, jobDataMapCustomizer, null);
    }

    public void scheduleJob(String jobKeyIdentity, String jobKeyType, Class<? extends Job> jobClass, TriggerCustomizer triggerCustomizer) {
        scheduleJob(jobKeyIdentity, jobKeyType, jobClass, null, triggerCustomizer);
    }

    @Override
    public void rescheduleJob(String jobKeyIdentity, String jobKeyType) {
        rescheduleJob(jobKeyIdentity, jobKeyType, null);
    }

    public void rescheduleJob(String jobKeyIdentity, String jobKeyType, TriggerCustomizer triggerCustomizer) {
        try {
            var scheduler = schedulerFactoryBean.getScheduler();
            var jobKey = getJobKeyByIdentity(jobKeyIdentity, jobKeyType);

            var triggerKey = new TriggerKey(
                    QrtzUtils.getJobKeyByIdentity(jobKeyIdentity, jobKeyType),
                    resourceTriggerGroup
            );

            if (!scheduler.checkExists(jobKey)) {
                return;
            }
            if (!scheduler.checkExists(triggerKey)) {
                return;
            }

            Trigger oldTrigger = scheduler.getTrigger(triggerKey);

            TriggerBuilder<Trigger> triggerBuilder = (TriggerBuilder<Trigger>) oldTrigger.getTriggerBuilder()
                    .withIdentity(triggerKey);

            if (triggerCustomizer != null) {
                triggerCustomizer.customize(triggerBuilder);
            } else {
                triggerCustomizer(triggerBuilder);
            }

            Trigger newTrigger = triggerBuilder.build();

            Date nextFireTime = scheduler.rescheduleJob(triggerKey, newTrigger);
            log.info(getLogMsg(nextFireTime, jobKey));
        } catch (SchedulerException e) {
            log.error(e.getMessage(), e);
            throw new CztRuntimeException(Messages.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    // TODO: check app exception handling
    public void scheduleJob(String jobKeyIdentity, String jobKeyType, Class<? extends Job> jobClass, JobDataMapCustomizer jobDataMapCustomizer, TriggerCustomizer triggerCustomizer) {
        try {
            var scheduler = schedulerFactoryBean.getScheduler();
            var jobKey = getJobKeyByIdentity(jobKeyIdentity, jobKeyType);

            if (scheduler.checkExists(jobKey)) {
                return;
            }

            var jobData = new JobDataMap();
            jobData.put(ID.name(), jobKeyIdentity);
            jobData.put(TYPE.name(), jobKeyType);
            jobData.put(LOGIN.name(), CurrentUser.getCurrentUserLogin());

            if (jobDataMapCustomizer != null) {
                jobDataMapCustomizer.customize(jobData);
            } else {
                jobDataCustomizer(jobData);
            }

            JobDetail jobDetail = newJob(jobClass)
                    .ofType(jobClass)
                    .withIdentity(jobKey)
                    .setJobData(jobData)
                    .build();

            TriggerBuilder<Trigger> triggerBuilder = newTrigger()
                    .withIdentity(new TriggerKey(
                            QrtzUtils.getJobKeyByIdentity(jobKeyIdentity, jobKeyType),
                            resourceTriggerGroup));

            if (triggerCustomizer != null) {
                triggerCustomizer.customize(triggerBuilder);
            } else {
                triggerCustomizer(triggerBuilder);
            }

            Trigger trigger = triggerBuilder.build();

            Date nextFireTime = scheduler.scheduleJob(jobDetail, trigger);
            log.info(getLogMsg(nextFireTime, jobKey));
        } catch (SchedulerException e) {
            log.error(e.getMessage(), e);
            throw new CztRuntimeException(Messages.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    /**
     * Customize the job data map for a scheduled job.
     * Can be overridden to customize the job data map for a scheduled job.
     *
     * @param customizer the job data map to customize
     */
    protected void jobDataCustomizer(final JobDataMap customizer) {
    }

    /**
     * Customize the job data map for a scheduled job.
     * Can be overridden to customize the job data map for a scheduled job.
     *
     * @param triggerBuilder the job data map to customize
     */
    protected void triggerCustomizer(final TriggerBuilder<?> triggerBuilder) {
    }

    // TODO: check app exception handling
    @Override
    public void deleteJobByIdentity(String id, String type) {
        try {
            var scheduler = schedulerFactoryBean.getScheduler();
            var jobKey = getJobKeyByIdentity(id, type);

            if (!scheduler.checkExists(jobKey)) {
                return;
            }

            scheduler.deleteJob(jobKey);
        } catch (SchedulerException e) {
            log.error(e.getMessage(), e);
            throw new CztRuntimeException(Messages.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    private String getLogMsg(Date nextFireTime, JobKey jobKey) {
        return String.format("""
                Locking: Trigger created: %s
                    Current time: %s
                    Next fire time: %s
                """, jobKey, new Date(), nextFireTime);
    }

    @Override
    public JobKey getJobKeyByIdentity(String id, String type) {
        return new JobKey(QrtzUtils.getJobKeyByIdentity(id, type), resourceJobGroup);
    }

    @Override
    public List<JobKey> getJobKeyByIdentity(List<LockItem> items) {
        return items.stream().map(it -> getJobKeyByIdentity(it.resId(), it.resType())).toList();
    }
}