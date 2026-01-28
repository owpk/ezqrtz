package com.ocrv.helper.quartz.config;

import com.ocrv.helper.quartz.service.JobsListenerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Trigger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.PropertiesFactoryBean;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;
import org.springframework.scheduling.quartz.SpringBeanJobFactory;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.io.IOException;
import java.util.Properties;

@RequiredArgsConstructor
@Slf4j
public class QuartzConfig {

    @Value("${czt.quartz.config.path:quartz.properties}")
    private String quartzConfigPath;

    /**
     * Main quartz bean configuration
     */
    @Bean
    SchedulerFactoryBean schedulerFactoryBean(DataSource dataSource,
                                              PlatformTransactionManager txManager,
                                              SpringBeanJobFactory jobFactory,
                                              JobsListenerService jobsListenerService, Trigger... triggers) throws IOException {

        var schedulerFactory = new SchedulerFactoryBean();
        schedulerFactory.setQuartzProperties(quartzProps());
        schedulerFactory.setDataSource(dataSource);
        schedulerFactory.setTransactionManager(txManager);
        schedulerFactory.setJobFactory(jobFactory);
        schedulerFactory.setGlobalJobListeners(jobsListenerService);
        schedulerFactory.setStartupDelay(5);
        schedulerFactory.setOverwriteExistingJobs(true);

        if (triggers != null && triggers.length > 0) {
            schedulerFactory.setTriggers(triggers);
            log.info("Quartz triggers: {}", triggers.length);
        }

        return schedulerFactory;
    }

    /**
     * Job factory with current application context to inject beans into job
     * instances
     */
    @Bean
    SpringBeanJobFactory springBeanJobFactory(ApplicationContext ctx) {
        var jobFactory = new AutowiringSpringBeanJobFactory();
        jobFactory.setApplicationContext(ctx);
        return jobFactory;
    }

    /**
     * Quartz properties
     */
    private Properties quartzProps() throws IOException {
        var factoryBean = new PropertiesFactoryBean();
        factoryBean.setLocation(new ClassPathResource(quartzConfigPath));
        factoryBean.afterPropertiesSet();
        return factoryBean.getObject();
    }

    @Bean
    CommandLineRunner printQuartzConfig(SchedulerFactoryBean schedulerFactoryBean) {
        return args -> {
            var scheduler = schedulerFactoryBean.getScheduler();
            log.info("""
                            
                            --- Quartz Scheduler Info ---
                            Scheduler Name: {}
                            Instance ID: {}
                            Scheduler Class: {}
                            Is Started: {}
                            Is In Standby Mode: {}
                            Is Shutdown: {}
                            Job Store Class: {}
                            Thread Pool Class: {}
                            Number of Jobs Executed: {}
                            Clustered: {}
                            Version: {}
                            --------------------------------
                            
                            """, scheduler.getSchedulerName(),
                    scheduler.getSchedulerInstanceId(),
                    scheduler.getClass().getName(),
                    scheduler.isStarted(),
                    scheduler.isInStandbyMode(),
                    scheduler.isShutdown(),
                    scheduler.getMetaData().getJobStoreClass().getName(),
                    scheduler.getMetaData().getThreadPoolClass().getName(),
                    scheduler.getMetaData().getNumberOfJobsExecuted(),
                    scheduler.getMetaData().isJobStoreClustered(),
                    scheduler.getMetaData().getVersion());
        };
    }

}