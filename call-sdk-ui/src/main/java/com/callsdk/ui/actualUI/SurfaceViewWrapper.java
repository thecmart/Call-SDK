package com.callsdk.ui.actualUI;

import static com.callsdk.ui.actualCore.Keys.TAG;

import com.callsdk.ui.actualCore.Config;
import com.webrtc.call_sdk_ui.R;

import org.webrtc.Logging;
import org.webrtc.VideoFrame;
import org.webrtc.VideoSink;

public class SurfaceViewWrapper implements VideoSink {

    private VideoSink target;

    // The purpose of this class is to allow for the view to be switched between the small window
    // and the full screen window.
    @Override
    public void onFrame(VideoFrame videoFrame) {

        if (target == null) {
            Logging.d(TAG, Config.getContext().getString(R.string.target_is_null));
            return;
        }

        target.onFrame(videoFrame);

    }

    synchronized public void setTarget(VideoSink target) {
        this.target = target;
    }
}
