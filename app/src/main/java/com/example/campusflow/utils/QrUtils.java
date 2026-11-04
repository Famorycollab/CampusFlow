package com.example.campusflow.utils;

public class QrUtils {
    private static final String PREFIX = "campusflow:service:";
    private static final String ALT_PREFIX = "CAMPUSFLOW_SVC_";

    public static String build(int serviceId) { return PREFIX + serviceId; }

    public static int parseServiceId(String content) {
        if (content == null) return -1;
        if (content.startsWith(PREFIX)) {
            try {
                return Integer.parseInt(content.substring(PREFIX.length()).trim());
            } catch (NumberFormatException e) {
                return -1;
            }
        }
        if (content.startsWith(ALT_PREFIX)) {
            try {
                return Integer.parseInt(content.substring(ALT_PREFIX.length()).trim());
            } catch (NumberFormatException e) {
                return -1;
            }
        }
        return -1;
    }
}
