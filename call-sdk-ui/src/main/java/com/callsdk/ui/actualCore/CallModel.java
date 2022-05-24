package com.callsdk.ui.actualCore;

import com.callsdk.ui.actualUI.CallActivity;

public class CallModel {

    Integer callType;
    String otherUserId;
    Boolean initiator;
    CallDelegate callDelegate;

    public CallModel(Integer callType, String otherUserId, Boolean initiator, CallActivity callActivity) {

        // These variables will be used in the CallModel at a later time. Right now the CallModel
        // isn't really doing anything.
        this.callType = callType;
        this.otherUserId = otherUserId;
        this.initiator = initiator;

        // Here the fragment that contains the current call is connected to the CallManager as a delegate.
        CallManager callManager = CallManager.getInstance();
        if (callType == 1) {
            callDelegate = (CallDelegate) callActivity.callFragment;
        }
        else {
            callDelegate = null;
        }

        // From the here the call is triggered.
        callManager.initiateCall(otherUserId, callDelegate, callActivity, initiator, callType);
    }
}
