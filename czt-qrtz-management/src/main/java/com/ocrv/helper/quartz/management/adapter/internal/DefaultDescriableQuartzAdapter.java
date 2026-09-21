package com.ocrv.helper.quartz.management.adapter.internal;

import com.ocrv.helper.quartz.management.api.model.AdapterInfo;
import com.ocrv.helper.quartz.management.api.DescriableSchedulerManager;
import com.ocrv.helper.quartz.management.api.ex.JobNotFound;
import com.ocrv.helper.quartz.management.api.model.JobDef;
import com.ocrv.helper.quartz.management.api.model.RemoteAdapterInfo;
import com.ocrv.helper.quartz.management.api.model.SchedulerStatus;
import io.vavr.control.Try;
import org.jspecify.annotations.NullMarked;
import org.quartz.Scheduler;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

@NullMarked
public class DefaultDescriableQuartzAdapter extends InternalQuartzSchedulerManagerAdapter implements DescriableSchedulerManager {
    private final AdapterInfo props;

    public DefaultDescriableQuartzAdapter(Scheduler scheduler,
                                          AdapterInfo adapterInfo) {
        super(scheduler);
        this.props = adapterInfo;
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
        return props.jobInfoRegistry().getAllJobs()
                .stream().sorted(Comparator.comparing(JobDef::getId))
                .toList();
    }

    @Override
    public JobDef<Map<String, Class<?>>> getJobDefinition(String id) {
        return props.jobInfoRegistry().getById(id)
                .orElseThrow(() -> new JobNotFound("Job not found by id: " + id));
    }
}