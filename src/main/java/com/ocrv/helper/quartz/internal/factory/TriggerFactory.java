package com.ocrv.helper.quartz.internal.factory;

import com.ocrv.helper.quartz.internal.model.CronTriggerDefinition;
import com.ocrv.helper.quartz.internal.model.OnceTriggerDefinition;
import com.ocrv.helper.quartz.internal.model.RepeatTriggerDefinition;
import com.ocrv.helper.quartz.internal.model.ScheduleRequest;
import lombok.experimental.UtilityClass;
import org.quartz.Trigger;
import org.springframework.stereotype.Component;

import java.util.Date;

import static org.quartz.CronScheduleBuilder.cronSchedule;
import static org.quartz.SimpleScheduleBuilder.simpleSchedule;
import static org.quartz.TriggerBuilder.newTrigger;

@Component
public record TriggerFactory() {

    public Trigger create(ScheduleRequest request) {
        var builder = newTrigger()
                .withIdentity(
                        request.identity(),
                        request.triggerGroup()
                );

        if (request.description() != null)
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

}