package com.ocrv.helper.quartz.management;

import com.ocrv.helper.quartz.core.exception.CztQuartzException;
import com.ocrv.helper.quartz.core.exception.JobCollisionException;
import com.ocrv.helper.quartz.management.api.rest.ex.CztRemoteSchedulerOperationException;
import com.ocrv.helper.quartz.management.api.rest.ex.AdapterNotFoundException;
import com.ocrv.helper.quartz.management.api.rest.ex.CztSchedulerManagementException;
import com.ocrv.helper.quartz.management.api.rest.ex.JobNotFound;
import com.ocrv.helper.quartz.management.api.rest.ex.SchedulerOperationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice(basePackageClasses = V1SchedulingManagementController.class)
public class SchedulerManagementAdvice {

    @ExceptionHandler({
            CztSchedulerManagementException.class,
            CztRemoteSchedulerOperationException.class,
            CztQuartzException.class
    })
    public ResponseEntity<String> handleSchedulerOperationException(RuntimeException e) {
        var entry = extractErrorCode(e);
        var msg = entry.errCode + ": " + e.getMessage();
        return ResponseEntity.status(entry.httpStatus).body(msg);
    }

    private ErrEntry extractErrorCode(RuntimeException e) {
        return switch (e) {
            case CztSchedulerManagementException cztGeneral -> extractManagementException(cztGeneral);
            case CztRemoteSchedulerOperationException _ -> new ErrEntry(HttpStatus.INTERNAL_SERVER_ERROR, "REMOTE_SCHEDULER_OPERATION_ERROR");
            case CztQuartzException cztQuartz -> extractInternalException(cztQuartz);
            default -> new ErrEntry(HttpStatus.INTERNAL_SERVER_ERROR, "UNKNOWN_ERROR");
        };
    }

    private ErrEntry extractManagementException(CztSchedulerManagementException e) {
        return switch (e) {
            case AdapterNotFoundException _ -> new ErrEntry(HttpStatus.NOT_FOUND, "ADAPTER_NOT_FOUND");
            case JobNotFound _ -> new ErrEntry(HttpStatus.NOT_FOUND, "JOB_NOT_FOUND");
            case SchedulerOperationException _ -> new ErrEntry(HttpStatus.INTERNAL_SERVER_ERROR, "SCHEDULER_OPERATION_ERROR");
            default -> new ErrEntry(HttpStatus.INTERNAL_SERVER_ERROR, "UNKNOWN_ERROR");
        };
    }

    private ErrEntry extractInternalException(CztQuartzException e) {
        return switch (e) {
            case JobCollisionException _ -> new ErrEntry(HttpStatus.CONFLICT, "JOB_COLLISION");
            case com.ocrv.helper.quartz.core.exception.SchedulerOperationException _ ->
                    new ErrEntry(HttpStatus.INTERNAL_SERVER_ERROR, "SCHEDULER_OPERATION_ERROR");
            default -> new ErrEntry(HttpStatus.INTERNAL_SERVER_ERROR, "UNKNOWN_ERROR");
        };
    }

    public record ErrEntry(HttpStatus httpStatus, String errCode) {}
}
