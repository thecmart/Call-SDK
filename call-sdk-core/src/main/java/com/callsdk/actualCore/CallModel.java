package com.callsdk.actualCore;

import android.content.Context;

import androidx.annotation.Nullable;

import com.callsdk.actualUI.SurfaceViewWrapper;

public class CallModel {

    Integer callType;
    String otherUserId;
    Boolean initiator;
    CallDelegate callDelegate;

    public CallModel(Integer callType, String otherUserId, Boolean initiator, Context context, CallDelegate callDelegate) {

        // These variables will be used in the CallModel at a later time. Right now the CallModel
        // isn't really doing anything.
        this.callType = callType;
        this.otherUserId = otherUserId;
        this.initiator = initiator;
        this.callDelegate = callDelegate;

        // Here the fragment that contains the current call is connected to the CallManager as a delegate.
        CallManager callManager = CallManager.getInstance();
        if (callType == 1) {
            callManager.initiateCall(otherUserId, initiator, callType, context, callDelegate);
        }
        else {
            callManager.initiateCall(otherUserId, initiator, callType, context, null);
        }

        // From the here the call is triggered.
    }
}
