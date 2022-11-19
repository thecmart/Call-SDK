package com.callsdk.core.NotificationPack;

public interface CallNotificationHandler {

    void sendNotifications(String usertoken, String userName, String userUid, String callType);
}
