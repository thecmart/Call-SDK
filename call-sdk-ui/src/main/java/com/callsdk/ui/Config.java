package com.callsdk.ui;

import com.webrtc.call_sdk_ui.R;

public class Config {

    public static Config instance;
    public static long RING_TIMEOUT_TIME;
    public static long CALL_TIMEOUT_TIME;
    public static FirebaseUserDataRetrievalInterface firebaseUserDataRetrievalInterface;
    public static int defaultProfilePlaceholder = R.drawable.icn_100_profile;
    public static String stunServer;

    // We can only have one instance of the Config file at any given time.
    public static Config getInstance() {
        if (instance == null) {
            instance = new Config();
        }
        return instance;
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

    // This is the interface that connects it with the client's user database, so that this app can retrieve the user's name and avatar image url.

    public static void setFirebaseUserDataRetrievalInterface(FirebaseUserDataRetrievalInterface firebaseUserDataRetrievalInterface) {
        Config.firebaseUserDataRetrievalInterface = firebaseUserDataRetrievalInterface;
    }

    public static FirebaseUserDataRetrievalInterface getFirebaseUserDataRetrievalInterface () {
        return Config.firebaseUserDataRetrievalInterface;
    }
}
