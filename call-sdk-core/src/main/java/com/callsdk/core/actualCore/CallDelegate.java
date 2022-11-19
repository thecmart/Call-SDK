package com.callsdk.core.actualCore;

import com.callsdk.core.actualUI.SurfaceViewWrapper;

public interface CallDelegate {

    // This connects the Video Call Fragment to the Call Manager.
    // One must move the views of the local user and the other caller to the Call Manager
    // so that they can be integrated into the WebRTC code and connected to the call.

    SurfaceViewWrapper getSmallVideoView();
    SurfaceViewWrapper getLargeVideoView();
}
