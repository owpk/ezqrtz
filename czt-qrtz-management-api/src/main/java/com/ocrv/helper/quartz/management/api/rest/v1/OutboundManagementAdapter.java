package com.ocrv.helper.quartz.management.api.rest.v1;

import com.ocrv.helper.quartz.management.api.ex.RemoteSchedulerOperation;
import com.ocrv.helper.quartz.management.api.model.RemoteAdapterInfo;
import com.ocrv.helper.quartz.management.api.model.RemoteSchedulerProps;
import com.ocrv.helper.quartz.management.api.model.TriggerDef;
import com.ocrv.helper.quartz.management.api.rest.v1.dto.JobDefDto;
import com.ocrv.helper.quartz.management.api.rest.v1.dto.JobDefInfoDto;
import com.ocrv.helper.quartz.management.api.rest.v1.dto.TriggerDefCreateDto;
import com.ocrv.helper.quartz.management.api.rest.v1.dto.TriggerDefUpdateDto;
import com.ocrv.helper.quartz.management.api.rest.v1.dto.TriggerModifiedResult;
import org.jspecify.annotations.NullMarked;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@NullMarked
public interface OutboundManagementAdapter {

    List<RemoteSchedulerProps> listAdapters();

    JobDefDto getJob(
            String id,
            String adapterId) throws RemoteSchedulerOperation;

    JobDefInfoDto getJobDefinition(
            String id,
            String adapterId) throws RemoteSchedulerOperation;

    List<JobDefInfoDto> listJobs(
            String adapterId) throws RemoteSchedulerOperation;

    TriggerDef getTrigger(
            String id,
            String adapterId) throws RemoteSchedulerOperation;

    Set<String> listTriggerGroups(
            String adapterId) throws RemoteSchedulerOperation;

    List<TriggerDef> listTriggers(
            String adapterId,
            String id,
            String description,
            String group,
            String name,
            String cronExpression,
            LocalDateTime nextFireTimeFrom,
            LocalDateTime nextFireTimeTo) throws RemoteSchedulerOperation;

    TriggerModifiedResult createTrigger(
            TriggerDefCreateDto def,
            String adapterId,
            LocalDateTime startAt,
            LocalDateTime endAt) throws RemoteSchedulerOperation;

    TriggerModifiedResult updateTrigger(
            TriggerDefUpdateDto def,
            String adapterId,
            LocalDateTime startAt,
            LocalDateTime endAt) throws RemoteSchedulerOperation;

    TriggerModifiedResult startTrigger(
            String id,
            String adapterId) throws RemoteSchedulerOperation;

    TriggerModifiedResult stopTrigger(
            String id,
            String adapterId) throws RemoteSchedulerOperation;

    RemoteAdapterInfo getInfo(
            String adapterId) throws RemoteSchedulerOperation;

}
