package com.callsdk.ui;

public interface CallDelegate {
    SurfaceViewWrapper getLocalVideoView();
    SurfaceViewWrapper getRemoteVideoView();
    void endCall(String remoteOrLocal);
}
