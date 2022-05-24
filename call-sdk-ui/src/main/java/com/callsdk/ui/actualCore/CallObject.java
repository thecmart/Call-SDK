package com.callsdk.ui.actualCore;

public class CallObject {

    public Integer callType;
    public Integer callDuration;
    public Boolean initiator;
    public String otherUserId;

    public CallObject (Integer callType, Boolean initiator, String otherUserId) {

        // We are not using this object yet.
        this.callType = callType;
        this.initiator = initiator;
        this.otherUserId = otherUserId;
    }
}
