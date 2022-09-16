package com.callsdk.call_sdk_notifications;

public class PushNotificationPayload {

    private String userName;
    private String userUid;
    private String callType;
    private String email;

    public PushNotificationPayload(String userName, String userUid, String callType, String email) {

        this.userName = userName;
        this.userUid = userUid;
        this.callType = callType;
        this.email = email;
    }

    public PushNotificationPayload() {
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String title) {
        this.userName = title;
    }

    public String getUserUid() {
        return userUid;
    }

    public void setUserUid(String message) {
        this.userUid = message;
    }

    public String getCallType() {
        return callType;
    }

    public void setCallType(String callType) {
        this.callType = callType;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
