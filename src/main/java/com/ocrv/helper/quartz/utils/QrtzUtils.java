package com.ocrv.helper.quartz.utils;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class QrtzUtils {

    public static String getLockingId(String id, String type) {
        return id + "_" + type;
    }
}
