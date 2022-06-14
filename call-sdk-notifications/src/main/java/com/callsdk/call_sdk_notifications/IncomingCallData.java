package com.callsdk.call_sdk_notifications;

public class IncomingCallData {

    private String userName;
    private String userUid;
    private String callType;

    public IncomingCallData(String userName, String userUid, String callType) {

        this.userName = userName;
        this.userUid = userUid;
        this.callType = callType;
    }

    public IncomingCallData() {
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
}
