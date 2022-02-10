package com.callsdk.ui;

import io.reactivex.disposables.Disposable;

public class CallModel {

    public Disposable toastMessageDisposable;
    public Disposable disconnectWithErrorMessageDisposable;
    Integer callType;
    String otherUserId;
    Boolean initiator;

    public CallModel(Integer callType, String otherUserId, Boolean initiator, CallActivity callActivity2) {

        // These variables will be used in the CallModel at a later time. Right now the CallModel
        // isn't really doing anything.
        this.callType = callType;
        this.otherUserId = otherUserId;
        this.initiator = initiator;

        // Here the fragment that contains the current call is connected to the CallManager as a delegate.
        CallManager callManager = CallManager.getInstance();
        CallDelegate callDelegate = (CallDelegate) callActivity2.callFragment;
        callManager.initiateCall(otherUserId, callDelegate, callActivity2, initiator, callType);

        // Must find a better way of getting these publish subject messages to the CallActivity.
        toastMessageDisposable = callManager.getPublishSubject().subscribe(callActivity2::makeToast);
        disconnectWithErrorMessageDisposable = callManager.getPublishSubjectDisconnectWithErrorMessage().subscribe(callActivity2::disconnectWithErrorMessage);

    }
}
