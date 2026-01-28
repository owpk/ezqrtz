package com.ocrv.helper.quartz.api;

import com.ocrv.helper.quartz.exception.JobCollisionException;
import org.quartz.JobDetail;
import org.quartz.Scheduler;

/**
 * Strategy to handle job collisions.
 *
 * @author vyacheslav.vorobev
 */
@FunctionalInterface
public interface JobCollisionHandlingStrategy {

    void handle(Scheduler scheduler, JobDetail jobDetail) throws JobCollisionException;
}
