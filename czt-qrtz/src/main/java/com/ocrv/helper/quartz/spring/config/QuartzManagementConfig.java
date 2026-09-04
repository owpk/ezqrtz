package com.ocrv.helper.quartz.spring.config;

import com.ocrv.helper.quartz.management.adapter.DefaultSchedulerManagementAdapter;
import com.ocrv.helper.quartz.management.adapter.InternalAdapterProps;
import com.ocrv.helper.quartz.management.api.InboundSchedulerManager;
import org.quartz.Scheduler;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QuartzManagementConfig {

    @Bean
    @ConditionalOnBean(Scheduler.class)
    public InboundSchedulerManager defaultAdapter(
            Scheduler scheduler,
            InternalAdapterProps internalAdapterProps) {
        return new DefaultSchedulerManagementAdapter(scheduler, internalAdapterProps);
    }
}
