package com.callsdk.actualCore;

import android.content.Context;

import com.callsdk.call_sdk_core.R;

public class Config {

    protected static Config instance;
    protected static long RING_TIMEOUT_TIME;
    protected static long CALL_TIMEOUT_TIME;
    protected static Context context;
    protected static int defaultProfilePlaceholder = R.drawable.icn_100_profile;
    protected static String stunServer;
    protected static String connectActivity;
    protected static String serverKey;

    public static String getServerKey() {
        return serverKey;
    }

    public static void setServerKey(String serverKey) {
        Config.serverKey = serverKey;
    }

    public static String getFirebaseMessagingServerKey() {
        return firebaseMessagingServerKey;
    }

    public static void setFirebaseMessagingServerKey(String firebaseMessagingServerKey) {
        Config.firebaseMessagingServerKey = firebaseMessagingServerKey;
    }

    protected static String firebaseMessagingServerKey;

    public static long getOnlineCheckTimeoutTime() {
        return ONLINE_CHECK_TIMEOUT_TIME;
    }

    public static void setOnlineCheckTimeoutTime(long onlineCheckTimeoutTime) {
        ONLINE_CHECK_TIMEOUT_TIME = onlineCheckTimeoutTime;
    }

    public static long getOnlineReportInterval() {
        return ONLINE_REPORT_INTERVAL;
    }

    public static void setOnlineReportInterval(long onlineReportInterval) {
        ONLINE_REPORT_INTERVAL = onlineReportInterval;
    }

    protected static long ONLINE_CHECK_TIMEOUT_TIME;
    protected static long ONLINE_REPORT_INTERVAL;


    public static String getConnectActivity() {
        return connectActivity;
    }

    public static void setConnectActivity(String connectActivity) {
        Config.connectActivity = connectActivity;
    }

    // We can only have one instance of the Config file at any given time.
    public static Config getInstance() {
        if (instance == null) {
            instance = new Config();
        }
        return instance;
    }

    public static Context getContext() {
        return context;
    }

    public static void setContext(Context context) {
        Config.context = context;
    }

    public static String getStunServer() {
        return stunServer;
    }

    public static void setStunServer(String stunServer) {
        Config.stunServer = stunServer;
    }

    // This is the default user avatar image.

    public static int getDefaultProfilePlaceholder() {
        return defaultProfilePlaceholder;
    }

    public static void setDefaultProfilePlaceholder(int defaultProfilePlaceholder) {
        Config.defaultProfilePlaceholder = defaultProfilePlaceholder;
    }

    // This is the number of milliseconds a call runs for before it is cancelled.

    public static long getCallTimeoutTime() {
        return CALL_TIMEOUT_TIME;
    }

    public static void setCallTimeoutTime(long callTimeoutTime) {
        CALL_TIMEOUT_TIME = callTimeoutTime;
    }

    // This is the number of milliseconds the phone rings for before it is cancelled.
    public long getRingTimeoutTime() {
        return RING_TIMEOUT_TIME;
    }

    public static void setRingTimeoutTime(long TIMEOUT_TIME) {
        Config.RING_TIMEOUT_TIME = TIMEOUT_TIME;
    }
}
