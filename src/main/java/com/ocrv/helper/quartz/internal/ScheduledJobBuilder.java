package com.ocrv.helper.quartz.internal;

import com.ocrv.helper.quartz.api.CollisionStrategy;
import com.ocrv.helper.quartz.api.JobDataBuilder;
import com.ocrv.helper.quartz.internal.collision.CollisionStrategies;
import com.ocrv.helper.quartz.utils.CronExpressions;
import com.ocrv.helper.quartz.internal.model.CronTriggerDefinition;
import com.ocrv.helper.quartz.internal.model.OnceTriggerDefinition;
import com.ocrv.helper.quartz.internal.model.RepeatTriggerDefinition;
import com.ocrv.helper.quartz.internal.model.ScheduleRequest;
import com.ocrv.helper.quartz.internal.model.ScheduleResult;
import com.ocrv.helper.quartz.internal.model.TriggerDefinition;
import lombok.RequiredArgsConstructor;
import org.quartz.Job;
import org.quartz.Scheduler;
import org.quartz.SimpleTrigger;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.function.Consumer;

/**
 * Builder для создания и настройки запланированных задач Quartz.
 *
 * <p>Позволяет задавать параметры задачи (идентификатор, описание, группу, данные),
 * настраивать политику обработки коллизий при повторной регистрации и определять
 * триггер запуска (cron, одноразовый запуск, периодическое повторение).
 *
 * <p>Пример использования:
 * <pre>{@code
 * scheduledJobBuilder
 *     .identity("my-job")
 *     .description("Ежедневная обработка")
 *     .everyDay(LocalTime.of(8, 0))
 *     .data("param", "value")
 *     .schedule();
 * }</pre>
 *
 * @see ScheduleExecutor
 * @see CollisionStrategy
 *
 * @author Vyacheslav Vorobyev
 */
@RequiredArgsConstructor
public final class ScheduledJobBuilder {

    private final ScheduleExecutor executor;
    private final Class<? extends Job> jobClass;
    private String identity;
    private String description;
    private String jobGroup = Scheduler.DEFAULT_GROUP;
    private String triggerGroup = Scheduler.DEFAULT_GROUP;
    private boolean durable;
    private boolean requestRecovery;
    private CollisionStrategy collisionStrategy = CollisionStrategies.SKIP;
    private final JobDataBuilder jobDataBuilder = new JobDataBuilder();
    private TriggerDefinition trigger;

    /**
     * Устанавливает уникальный идентификатор задачи.
     *
     * @param identity идентификатор задачи
     * @return этот билдер
     */
    public ScheduledJobBuilder identity(String identity) {
        this.identity = identity;
        return this;
    }

    /**
     * Устанавливает описание задачи.
     *
     * @param description описание
     * @return этот билдер
     */
    public ScheduledJobBuilder description(String description) {
        this.description = description;
        return this;
    }

    /**
     * Устанавливает группу задач. По умолчанию используется {@code DEFAULT_GROUP}.
     *
     * @param group имя группы
     * @return этот билдер
     */
    public ScheduledJobBuilder jobGroup(String group) {
        this.jobGroup = group;
        return this;
    }

    /**
     * Устанавливает группу триггеров. По умолчанию используется {@code DEFAULT_GROUP}.
     *
     * @param group имя группы
     * @return этот билдер
     */
    public ScheduledJobBuilder triggerGroup(String group) {
        this.triggerGroup = group;
        return this;
    }

    /**
     * Делает задачу «долговечной» (durable). Долговечная задача выполняется
     * даже при отсутствии активных триггеров.
     *
     * @return этот билдер
     */
    public ScheduledJobBuilder durable() {
        this.durable = true;
        return this;
    }

    /**
     * Включает запрос восстановления задачи. При восстановлении планировщика
     * задачи с флагом recovery будут перезапущены.
     *
     * @return этот билдер
     */
    public ScheduledJobBuilder requestRecovery() {
        this.requestRecovery = true;
        return this;
    }

    /**
     * Устанавливает политику обработки коллизий при попытке регистрации
     * уже существующей задачи.
     *
     * @param strategy стратегия обработки коллизий
     * @return этот билдер
     */
    public ScheduledJobBuilder collision(CollisionStrategy strategy) {
        this.collisionStrategy = strategy;
        return this;
    }

    /**
     * Добавляет пар ключ-значение в данные задачи. Эти данные будут доступны
     * при выполнении задачи через {@code JobExecutionContext}.
     *
     * @param key   ключ
     * @param value значение
     * @return этот билдер
     */
    public ScheduledJobBuilder data(String key, Object value) {
        jobDataBuilder.put(key, value);
        return this;
    }

    /**
     * Добавляет данные задачи через Consumer для более гибкой настройки.
     *
     * @param consumer обработчик для заполнения данных
     * @return этот билдер
     */
    public ScheduledJobBuilder data(Consumer<JobDataBuilder> consumer) {
        consumer.accept(jobDataBuilder);
        return this;
    }

    /**
     * Устанавливает cron-выражение для расписания задачи.
     *
     * @param expression cron-выражение
     * @return этот билдер
     */
    public ScheduledJobBuilder cron(String expression) {
        this.trigger = new CronTriggerDefinition(expression);
        return this;
    }

    /**
     * Запускает задачу один раз немедленно.
     *
     * @return этот билдер
     */
    public ScheduledJobBuilder startNow() {
        return startAt(Instant.now());
    }

    /**
     * Запускает задачу один раз в указанный момент времени.
     *
     * @param instant момент запуска
     * @return этот билдер
     */
    public ScheduledJobBuilder startAt(Instant instant) {
        this.trigger = new OnceTriggerDefinition(instant);
        return this;
    }

    /**
     * Запускает задачу один раз в указанный момент времени.
     *
     * @param dateTime момент запуска в системной временной зоне
     * @return этот билдер
     */
    public ScheduledJobBuilder startAt(LocalDateTime dateTime) {
        return startAt(dateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * Настраивает задачу на периодическое повторение с указанной периодичностью.
     * Повторяется неограниченное число раз.
     *
     * @param interval интервал между запусками
     * @return этот билдер
     */
    public ScheduledJobBuilder repeat(Duration interval) {
        return repeat(interval, SimpleTrigger.REPEAT_INDEFINITELY);
    }

    /**
     * Настраивает задачу на периодическое повторение с указанной периодичностью
     * и ограниченным числом повторов.
     *
     * @param interval    интервал между запусками
     * @param repeatCount количество повторов (0 = один запуск)
     * @return этот билдер
     */
    public ScheduledJobBuilder repeat(Duration interval, int repeatCount) {
        this.trigger = new RepeatTriggerDefinition(interval, repeatCount);
        return this;
    }

    /**
     * Запускает задачу ежедневно в указанное время.
     *
     * @param time время запуска в течение дня
     * @return этот билдер
     */
    public ScheduledJobBuilder everyDay(LocalTime time) {
        return cron(CronExpressions.daily(time));
    }

    /**
     * Запускает задачу в будние дни (Пн–Пт) в указанное время.
     *
     * @param time время запуска
     * @return этот билдер
     */
    public ScheduledJobBuilder weekdays(LocalTime time) {
        return cron(CronExpressions.weekdays(time));
    }

    /**
     * Запускает задачу в выходные дни (Сб, Вс) в указанное время.
     *
     * @param time время запуска
     * @return этот билдер
     */
    public ScheduledJobBuilder weekends(LocalTime time) {
        return cron(CronExpressions.weekends(time));
    }

    /**
     * Запускает задачу еженедельно в указанные дни недели и время.
     *
     * @param time  время запуска
     * @param days  дни недели
     * @return этот билдер
     */
    public ScheduledJobBuilder everyWeek(LocalTime time, DayOfWeek... days) {
        return cron(CronExpressions.weekly(time, days));
    }

    /**
     * Запускает задачу ежемесячно в указанный день месяца и время.
     *
     * @param dayOfMonth день месяца (1–31)
     * @param time       время запуска
     * @return этот билдер
     */
    public ScheduledJobBuilder everyMonth(int dayOfMonth, LocalTime time) {
        return cron(CronExpressions.monthly(dayOfMonth, time));
    }

    /**
     * Создаёт и регистрирует задачу в планировщике Quartz.
     *
     * @throws IllegalStateException если не задан идентификатор задачи или не настроен триггер
     */
    public ScheduleResult schedule() {
        if (identity == null || identity.isBlank()) {
            throw new IllegalStateException("Job identity must be specified.");
        }
        if (trigger == null) {
            throw new IllegalStateException("Trigger must be configured.");
        }
        return executor.schedule(
                ScheduleRequest.builder()
                        .jobClass(jobClass)
                        .identity(identity)
                        .description(description)
                        .jobGroup(jobGroup)
                        .triggerGroup(triggerGroup)
                        .durable(durable)
                        .requestRecovery(requestRecovery)
                        .collisionStrategy(collisionStrategy)
                        .jobData(jobDataBuilder)
                        .trigger(trigger)
                        .build()
        );
    }
}