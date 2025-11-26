package com.ocrv.helper.quartz.config;

import lombok.RequiredArgsConstructor;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;
import org.springframework.scheduling.quartz.SpringBeanJobFactory;

import javax.sql.DataSource;
import java.util.List;
import java.util.Properties;

@Configuration
@RequiredArgsConstructor
public class QuartzConfig implements ApplicationContextAware {
    private final DataSource dataSource;
    private ApplicationContext applicationContext;

    /**
     * @author owpk
     * Main quartz bean configuration
     */
    @Bean
    public SchedulerFactoryBean schedulerFactoryBean(Trigger... triggers) {
        var schedulerFactory = new SchedulerFactoryBean();
        schedulerFactory.setQuartzProperties(quartzProps());
        schedulerFactory.setOverwriteExistingJobs(true);
        schedulerFactory.setAutoStartup(true);
        schedulerFactory.setWaitForJobsToCompleteOnShutdown(true);
        schedulerFactory.setDataSource(dataSource);
        schedulerFactory.setJobFactory(springBeanJobFactory());
        if (triggers != null && triggers.length != 0)
            schedulerFactory.setTriggers(triggers);
        return schedulerFactory;
    }

    /**
     * @author owpk
     * Job factory with current application context to inject beans into job instances
     */
    @Bean
    public SpringBeanJobFactory springBeanJobFactory() {
        AutowiringSpringBeanJobFactory jobFactory = new AutowiringSpringBeanJobFactory();
        jobFactory.setApplicationContext(applicationContext);
        return jobFactory;
    }

    /**
     * @author owpk
     * Quartz properties
     */
    private Properties quartzProps() {
        var properties = new Properties();
        properties.setProperty("org.quartz.scheduler.instanceName", "OCRV_QRTZ_SCHEDULER");
        properties.setProperty("org.quartz.scheduler.instanceId", "AUTO");
        properties.setProperty("org.quartz.jobStore.driverDelegateClass", "org.quartz.impl.jdbcjobstore.PostgreSQLDelegate");
        properties.setProperty("org.quartz.jobStore.isClustered", "true");
        return properties;
    }

    /**
     * @author owpk
     * Reschedule triggers after application reboot
     */
    private void rescheduleTriggers(List<Trigger> triggers, Scheduler scheduler) {
        triggers.forEach(it -> {
            try {
                if (!scheduler.checkExists(it.getKey())) {
                    scheduler.scheduleJob(it);
                } else {
                    scheduler.rescheduleJob(it.getKey(), it);
                }
            } catch (SchedulerException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
}