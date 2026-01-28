package com.ocrv.helper.quartz.utils;

public final class QrtzUtils {

    private QrtzUtils() {
    }

    public static String getLockingId(String id, String type) {
        return id + "_" + type;
    }
}
