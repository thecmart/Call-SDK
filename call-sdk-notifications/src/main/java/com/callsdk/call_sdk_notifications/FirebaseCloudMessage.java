package com.callsdk.call_sdk_notifications;

import android.os.Debug;

import com.callsdk.actualCore.CallManager;
import com.google.firebase.auth.FirebaseAuth;

import java.util.HashMap;

public class FirebaseCloudMessage {
    // public HashMap data;
    public String to;
    public HashMap android;
    public HashMap notification;

    public FirebaseCloudMessage(String to) {
        this.to = to;

        android = new HashMap();
        android.put("priority", "HIGH");
        android.put("channel_id", "news");

        HashMap<String, Object> androidNotification = new HashMap<>();
        androidNotification.put("channel_id", "news");

        android.put("notification", androidNotification);

        notification = new HashMap();
        notification.put("body", CallManager.getInstance().getOtherCallUser().getUsername());
        notification.put("title", "INCOMING CALL");
        notification.put("sound", "bell_phone");

    }

    public FirebaseCloudMessage() {
    }
}

// HashMap pushNotificationPayloadHashmap
//         this.data = pushNotificationPayloadHashmap;