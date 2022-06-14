package com.callsdk.actualCore;

import android.util.Log;

import com.callsdk.call_sdk_core.R;

import org.webrtc.CameraVideoCapturer;
import org.webrtc.VideoCapturer;

public class CameraSwitcher {

    public CameraSwitcher(VideoCapturer videoCapturer) {

        // This turns the videoCapturer into a CameraVideoCapturer so that you can have access to
        // the function that allows you to switch the camera.
        if (videoCapturer instanceof CameraVideoCapturer) {
            CameraVideoCapturer cameraVideoCapturer = (CameraVideoCapturer) videoCapturer;
            cameraVideoCapturer.switchCamera(null);
        }
        else {
            Log.d(Keys.TAG, Config.getContext().getString(R.string.capturer_is_not_camera));
        }
    }
}
