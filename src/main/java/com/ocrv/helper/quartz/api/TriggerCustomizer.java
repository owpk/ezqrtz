package com.ocrv.helper.quartz.api;

import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Customizes Quartz {@link Trigger} definitions using a builder pattern.
 *
 * @param <T> the type of {@link TriggerBuilder} being customized
 * @author vyacheslav vorobev
 */
public interface TriggerCustomizer<T extends TriggerBuilder<Trigger>> {

    /**
     * Customizes the given trigger builder using a trigger key mapper.
     *
     * @param triggerKeyMapper function to create a {@link TriggerKey} from a trigger name
     * @param triggerBuilder   the trigger builder to customize
     */
    void customize(Function<String, TriggerKey> triggerKeyMapper, T triggerBuilder);

    /**
     * Customizes the trigger builder using a fixed trigger group.
     *
     * @param triggerGroup the group name for the trigger
     * @tdparam triggerBuilder the trigger builder to customize
     */
    default void customize(String triggerGroup, T triggerBuilder) {
        customize(triggerName -> new TriggerKey(triggerName, triggerGroup), triggerBuilder);
    }

    /**
     * Attempts to retrieve an existing trigger from the scheduler using the provided key mapper and group.
     *
     * @param triggerKeyMapper function to create a {@link TriggerKey}
     * @param triggerGroup     the trigger group (used as input to the key mapper)
     * @param fb               the scheduler factory bean
     * @param exceptionHandler handler for any exceptions during lookup
     * @return an {@link Optional} containing the trigger if found, or empty if not
     */
    default Optional<Trigger> customize(Function<String, TriggerKey> triggerKeyMapper, String triggerGroup, SchedulerFactoryBean fb,
                                        Consumer<Throwable> exceptionHandler) {
        var key = triggerKeyMapper.apply(triggerGroup);
        try {
            var trigger = fb.getScheduler().getTrigger(key);
            return Optional.ofNullable(trigger);
        } catch (Exception e) {
            exceptionHandler.accept(e);
        }
        return Optional.empty();
    }
}
