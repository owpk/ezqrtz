package com.ocrv.helper.quartz.service;

public final class QrtzUtils {
    public static String getJobKeyByIdentity(String id, String type) {
        return id + ":" + type;
    }
}
