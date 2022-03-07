package com.callsdk.ui;

import android.net.Uri;

public class Config {

    public static Config instance;
    public static long TIMEOUT_TIME;
    public static FirebaseUserDataRetrievalInterface firebaseUserDataRetrievalInterface;
    public static Uri defaultUserImage;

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

    public static void setDefaultUserImage(Uri defaultUserImage) {
        Config.defaultUserImage = defaultUserImage;
    }

    public static Uri getDefaultUserImage() {
        return defaultUserImage;
    }

    public static void setFirebaseUserDataRetrievalInterface(FirebaseUserDataRetrievalInterface firebaseUserDataRetrievalInterface) {
        Config.firebaseUserDataRetrievalInterface = firebaseUserDataRetrievalInterface;
    }

    public static FirebaseUserDataRetrievalInterface getFirebaseUserDataRetrievalInterface () {
        return Config.firebaseUserDataRetrievalInterface;
    }
}
