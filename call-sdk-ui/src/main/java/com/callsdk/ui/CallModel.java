package com.callsdk.ui;

import android.app.Activity;

import org.webrtc.SurfaceViewRenderer;

import java.lang.ref.WeakReference;

import io.reactivex.disposables.Disposable;

public class CallModel implements CallDelegate {

    public CallManager callManager;
    private WeakReference<Activity> callActivity2;
    public Disposable toastMessageDisposable;
    public Disposable disconnectWithErrorMessageDisposable;
    Integer callType;
    String otherUserId;
    String myUserId;
    Boolean initiator;

    public CallModel(Integer callType, String otherUserId, Boolean initiator, CallActivity2 callActivity2) {

        this.callActivity2 = new WeakReference<>(callActivity2);
        this.callType = callType;
        this.otherUserId = otherUserId;
        this.initiator = initiator;

        CallManager callManager = CallManager.getInstance();
        this.callManager = callManager;

        // This MUST now be a call delegate. Make sure both the audio and video fragments are a call delegate.
        CallDelegate callDelegate = (CallDelegate) callActivity2.callFragment;

        callManager.initiateCall(otherUserId, callDelegate, callActivity2, initiator, callType);

        toastMessageDisposable = callManager.getPublishSubject().subscribe(callActivity2::makeToast);
        disconnectWithErrorMessageDisposable = callManager.getPublishSubjectDisconnectWithErrorMessage().subscribe(callActivity2::disconnectWithErrorMessage);

    }

/*    public void onCameraSwitch() {
        callManager.onCameraSwitch();
    }

    public boolean toggleMic() {
        return callManager.toggleMic();
    }*/

/*    public void onRecordActivated (String filename, int videoOutWidth, int videoOutHeight) {
        callManager.onRecordActivated(filename, videoOutWidth, videoOutHeight);
    }*/

    @Override
    public SurfaceViewRenderer getLocalVideoView() {
        return null;
    }

    @Override
    public SurfaceViewRenderer getRemoteVideoView() {
        return null;
    }

    @Override
    public void end() {
        // end the call.
    }
}
