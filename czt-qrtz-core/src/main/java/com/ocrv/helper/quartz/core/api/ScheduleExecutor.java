package com.ocrv.helper.quartz.core.api;

import com.ocrv.helper.quartz.core.exception.CztSchedulingException;
import com.ocrv.helper.quartz.core.model.ScheduleResult;
import org.jspecify.annotations.NullMarked;

/**
 * Исполнитель для планирования и перепланирования заданий.
 *
 * @param <T> тип запроса на планирование
 * @author Vyacheslav Vorobev
 */
@NullMarked
public interface ScheduleExecutor<T> {

    /**
     * Планирует новое задание на основе данного запроса.
     *
     * @param request запрос на планирование
     * @return результат операции планирования
     */
    ScheduleResult schedule(T request) throws CztSchedulingException;

    /**
     * Перепланирует существующее задание на основе данного запроса.
     *
     * @param request запрос на перепланирование
     * @return результат операции перепланирования
     */
    ScheduleResult reschedule(T request) throws CztSchedulingException;
}
