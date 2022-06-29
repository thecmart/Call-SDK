package com.callsdk.NotificationPack;

public interface CallNotificationHandler {

    void sendNotifications(String usertoken, String userName, String userUid, String callType);
}
