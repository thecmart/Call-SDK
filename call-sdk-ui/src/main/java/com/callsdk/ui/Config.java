package com.callsdk.ui;

import com.webrtc.call_sdk_ui.R;

public class Config {

    public static Config instance;
    public static long TIMEOUT_TIME;
    public static FirebaseUserDataRetrievalInterface firebaseUserDataRetrievalInterface;
    public static int defaultProfilePlaceholder = R.drawable.icn_100_profile;

    public static int getDefaultProfilePlaceholder() {
        return defaultProfilePlaceholder;
    }

    public static void setDefaultProfilePlaceholder(int defaultProfilePlaceholder) {
        Config.defaultProfilePlaceholder = defaultProfilePlaceholder;
    }

    public static Config getInstance() {
        if (instance == null) {
            instance = new Config();
        }
        return instance;
    }

    public long getTimeoutTime() {
        return TIMEOUT_TIME;
    }

    public static void setTimeoutTime(long TIMEOUT_TIME) {
        Config.TIMEOUT_TIME = TIMEOUT_TIME;
    }

    public static void setFirebaseUserDataRetrievalInterface(FirebaseUserDataRetrievalInterface firebaseUserDataRetrievalInterface) {
        Config.firebaseUserDataRetrievalInterface = firebaseUserDataRetrievalInterface;
    }

    public static FirebaseUserDataRetrievalInterface getFirebaseUserDataRetrievalInterface () {
        return Config.firebaseUserDataRetrievalInterface;
    }
}
