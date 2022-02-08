package com.callsdk.ui;

import android.app.Activity;

import java.lang.ref.WeakReference;

import io.reactivex.disposables.Disposable;

public class CallModel {

    public CallManager callManager;
    private WeakReference<Activity> callActivity2;
    public Disposable toastMessageDisposable;
    public Disposable disconnectWithErrorMessageDisposable;
    Integer callType;
    String otherUserId;
    Boolean initiator;

    public CallModel(Integer callType, String otherUserId, Boolean initiator, CallActivity callActivity2) {

        this.callActivity2 = new WeakReference<>(callActivity2);
        this.callType = callType;
        this.otherUserId = otherUserId;
        this.initiator = initiator;

        CallManager callManager = CallManager.getInstance();
        this.callManager = callManager;

        CallDelegate callDelegate = (CallDelegate) callActivity2.callFragment;

        callManager.initiateCall(otherUserId, callDelegate, callActivity2, initiator, callType);

        toastMessageDisposable = callManager.getPublishSubject().subscribe(callActivity2::makeToast);
        disconnectWithErrorMessageDisposable = callManager.getPublishSubjectDisconnectWithErrorMessage().subscribe(callActivity2::disconnectWithErrorMessage);

    }
}
