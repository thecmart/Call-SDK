package com.callsdk.ui;

import org.webrtc.SurfaceViewRenderer;

public interface CallDelegate {
    SurfaceViewRenderer getLocalVideoView();
    SurfaceViewRenderer getRemoteVideoView();
    void endCall(String remoteOrLocal);
}
