package com.callsdk.ui;

public interface CallDelegate {

    // This connects the Video Call Fragment to the Call Manager.
    // One must move the views of the local user and the other caller to the Call Manager,
    // and the end call button on the screen has to trigger the end call method in the Call Manager.

    SurfaceViewWrapper getLocalVideoView();
    SurfaceViewWrapper getRemoteVideoView();
    void endCall(String remoteOrLocal);
}
