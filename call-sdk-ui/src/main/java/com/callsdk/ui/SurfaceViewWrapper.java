package com.callsdk.ui;

import static com.callsdk.ui.Keys.TAG;

import org.webrtc.Logging;
import org.webrtc.VideoFrame;
import org.webrtc.VideoSink;

public class SurfaceViewWrapper implements VideoSink {

    private VideoSink target;

    @Override
    public void onFrame(VideoFrame videoFrame) {

        if (target == null) {
            Logging.d(TAG, "Dropping frame in wrapper because target is null.");
            return;
        }

        target.onFrame(videoFrame);

    }

    synchronized public void setTarget(VideoSink target) {
        this.target = target;
    }
}
