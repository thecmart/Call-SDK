package com.callsdk.ui;

public class CallObject {

    public Integer callType;
    public Integer callDuration;
    public Boolean initiator;
    public String otherUserId;

    public CallObject (Integer callType, Boolean initiator, String otherUserId) {

        // We are not using this yet.
        this.callType = callType;
        this.initiator = initiator;
        this.otherUserId = otherUserId;
        // Need to add a call timer staring when it is initialised.
    }
}
