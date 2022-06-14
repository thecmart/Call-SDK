package com.callsdk.call_sdk_notifications;

public class NotificationSender {
    public IncomingCallData incomingCallData;
    public String to;

    public NotificationSender(IncomingCallData incomingCallData, String to) {
        this.incomingCallData = incomingCallData;
        this.to = to;
    }

    public NotificationSender() {
    }
}