package com.callsdk.NotificationPack;

public interface CallNotificationHandlerInterface {

    void sendNotifications(String usertoken, String userName, String userUid, String callType);
}
