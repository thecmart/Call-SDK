package com.callsdk.call_sdk_notifications;

import java.util.HashMap;

public class FirebaseCloudMessage {
    public PushNotificationPayload data;
    public String to;
    // public HashMap android;

    public FirebaseCloudMessage(PushNotificationPayload data, String to) {
        this.data = data;
        this.to = to;
    }

    public FirebaseCloudMessage() {
    }
}