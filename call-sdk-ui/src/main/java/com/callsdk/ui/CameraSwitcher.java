package com.callsdk.ui;

import android.util.Log;

import org.webrtc.CameraVideoCapturer;
import org.webrtc.VideoCapturer;

public class CameraSwitcher {

    public CameraSwitcher(VideoCapturer videoCapturer) {

        if (videoCapturer instanceof CameraVideoCapturer) {
            CameraVideoCapturer cameraVideoCapturer = (CameraVideoCapturer) videoCapturer;
            cameraVideoCapturer.switchCamera(null);
        }
        else {
            Log.d(Keys.TAG, "Will not switch camera, video capturer is not a camera");
        }
    }
}
