package com.ocrv.helper.quartz.management.adapter;

import com.ocrv.helper.quartz.management.api.InboundSchedulerManager;
import com.ocrv.helper.quartz.management.ex.JobNotFound;
import com.ocrv.helper.quartz.management.model.JobDef;
import com.ocrv.helper.quartz.management.model.RemoteAdapterInfo;
import com.ocrv.helper.quartz.management.model.SchedulerStatus;
import com.ocrv.helper.quartz.management.spi.adapter.QuartzSchedulerManagerAdapter;
import io.vavr.control.Try;
import org.quartz.Scheduler;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class DefaultSchedulerManagementAdapter extends QuartzSchedulerManagerAdapter implements InboundSchedulerManager {
    private final InternalAdapterProps props;
    private final Map<String, JobDef<Map<String, Class<?>>>> jobDefMap;

    public DefaultSchedulerManagementAdapter(Scheduler scheduler,
                                             InternalAdapterProps internalAdapterProps) {
        super(scheduler);
        this.props = internalAdapterProps;
        this.jobDefMap = internalAdapterProps.jobInfoRegist().registeredJobs().stream()
                .collect(Collectors.toMap(JobDef::getId, Function.identity()));
    }

    @Override
    public RemoteAdapterInfo getInfo() {
        return Try.of(scheduler::getMetaData)
                .mapTry(it -> buildInfo(it.getSummary(), SchedulerStatus.STARTED, it.getSchedulerName(),
                        props.adapterId()))
                .getOrElseGet(e -> buildInfo(props.adapterDesc(), SchedulerStatus.ERROR, "Unknown scheduler instance",
                        props.adapterId()));
    }

    @Override
    public List<JobDef<Map<String, Class<?>>>> listJobs() {
        return new ArrayList<>(jobDefMap.values());
    }

    @Override
    public JobDef<Map<String, Class<?>>> getJobDefinition(String id) {
        return Optional.ofNullable(jobDefMap.get(id))
                .orElseThrow(() -> new JobNotFound("Job not found by id: " + id));
    }
}