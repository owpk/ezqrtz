package com.ocrv.helper.quartz.spring.config;

import java.io.Closeable;

import javax.sql.DataSource;

/**
 * Holder for the Quartz private {@link DataSource}.
 * <p>
 * The pool is deliberately not exposed as a {@code DataSource} bean:
 * <ul>
 * <li>{@code DataSourceAutoConfiguration.PooledDataSourceConfiguration} is
 * {@code @ConditionalOnMissingBean({DataSource.class, XADataSource.class})}, so a
 * {@code DataSource} bean declared by user configuration suppresses the pooled
 * application datasource (Hikari) built from {@code spring.datasource.*};</li>
 * <li>{@code DataSourcePoolMetricsAutoConfiguration} binds every {@code DataSource}
 * bean in the context to the {@code MeterRegistry}, which would publish metrics for a
 * pool the application does not own.</li>
 * </ul>
 * Wrapping the pool keeps Quartz connections isolated while leaving the application
 * datasource auto-configuration and its metrics untouched.
 */
public final class QuartzDataSourceHolder implements Closeable {

    private final String name;
    private final DataSource dataSource;

    public QuartzDataSourceHolder(String name, DataSource dataSource) {
        this.name = name;
        this.dataSource = dataSource;
    }

    /**
     * Pool name used for logging and pool administration.
     */
    public String getName() {
        return name;
    }

    /**
     * Underlying Quartz pool. Never registered as an application {@code DataSource}.
     */
    public DataSource getDataSource() {
        return dataSource;
    }

    /**
     * Detected by Spring as the inferred destroy method, so the wrapped pool is shut
     * down with the context.
     */
    @Override
    public void close() {
        if (dataSource instanceof AutoCloseable closeable) {
            try {
                closeable.close();
            } catch (Exception ex) {
                throw new IllegalStateException("Failed to close Quartz datasource " + name, ex);
            }
        }
    }
}
