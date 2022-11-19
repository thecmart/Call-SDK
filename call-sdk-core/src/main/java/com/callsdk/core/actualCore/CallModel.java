package com.callsdk.core.actualCore;

import android.content.Context;

public class CallModel {

    Integer callType;
    String otherUserId;
    Boolean initiator;
    CallDelegate callDelegate;

    public CallModel(Integer callType, String otherUserId, Boolean initiator, Context context, CallDelegate callDelegate) {

        this.callType = callType;
        this.otherUserId = otherUserId;
        this.initiator = initiator;
        this.callDelegate = callDelegate;

        // Here the fragment that contains the current call is connected to the CallManager as a delegate.
        CallManager callManager = CallManager.getInstance();

        // From the here the call is triggered.
        if (callType == 1) {
            callManager.initiateCall(otherUserId, initiator, callType, context, callDelegate);
        }
        else {
            callManager.initiateCall(otherUserId, initiator, callType, context, null);
        }
    }
}
