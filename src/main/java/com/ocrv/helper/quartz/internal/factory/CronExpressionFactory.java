package com.ocrv.helper.quartz.internal.factory;

import com.ocrv.helper.quartz.internal.model.DailyTriggerDefinition;
import com.ocrv.helper.quartz.internal.model.DailyType;
import com.ocrv.helper.quartz.internal.model.MonthlyTriggerDefinition;
import com.ocrv.helper.quartz.internal.model.WeeklyTriggerDefinition;
import lombok.experimental.UtilityClass;

import java.time.DayOfWeek;
import java.util.stream.Collectors;

@UtilityClass
public class CronExpressionFactory {

    public String daily(DailyTriggerDefinition definition) {

        var time = definition.time();

        String dayExpression = switch (definition.type()) {
            case EVERY_DAY -> "*";
            case WEEKDAYS -> "MON-FRI";
            case WEEKENDS -> "SAT,SUN";
        };

        return "%d %d %d ? * %s"
                .formatted(
                        time.getSecond(),
                        time.getMinute(),
                        time.getHour(),
                        dayExpression
                );
    }

    public String weekly(WeeklyTriggerDefinition definition) {

        var time = definition.time();

        String days = definition.days()
                .stream()
                .map(CronExpressionFactory::toQuartz)
                .collect(Collectors.joining(","));

        return "%d %d %d ? * %s"
                .formatted(
                        time.getSecond(),
                        time.getMinute(),
                        time.getHour(),
                        days
                );
    }

    public String monthly(MonthlyTriggerDefinition definition) {

        var time = definition.time();

        return "%d %d %d %d * ?"
                .formatted(
                        time.getSecond(),
                        time.getMinute(),
                        time.getHour(),
                        definition.dayOfMonth()
                );
    }

    private String toQuartz(DayOfWeek day) {

        return switch (day) {
            case MONDAY -> "MON";
            case TUESDAY -> "TUE";
            case WEDNESDAY -> "WED";
            case THURSDAY -> "THU";
            case FRIDAY -> "FRI";
            case SATURDAY -> "SAT";
            case SUNDAY -> "SUN";
        };

    }

}