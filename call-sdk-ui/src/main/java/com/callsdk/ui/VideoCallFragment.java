package com.callsdk.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import androidx.fragment.app.Fragment;

import com.webrtc.call_sdk_ui.R;

import org.webrtc.Logging;
import org.webrtc.RendererCommon;
import org.webrtc.SurfaceViewRenderer;
import org.webrtc.VideoFileRenderer;

public class VideoCallFragment extends Fragment implements View.OnTouchListener, CallDelegate {

    float dX, dY;
    Boolean blockVideo = false;
    Integer windowWidth;
    Integer windowHeight;
    Integer actionBarHeight = 0;
    public SurfaceViewRenderer pipRenderer;
    public SurfaceViewRenderer fullscreenRenderer;
    public GestureDetector gestureDetector;

    public final SurfaceViewWrapper largeSurfaceViewWrapper = new SurfaceViewWrapper();
    public final SurfaceViewWrapper smallSurfaceViewWrapper = new SurfaceViewWrapper();

    // Will need this one later.
    private RendererCommon.ScalingType scalingType;

    private boolean audioEnabled = true;
    private boolean isSwappedFeeds = true;
    private VideoFileRenderer videoFileRenderer;

    private long LONG_HOLD_TIMEOUT = ViewConfiguration.getLongPressTimeout();
    private long thisTouchTime;
    private long buttonHeldTime;

    public static final String TAG = "CallRTCClient_VIDEO";

    LinearLayout buttonLayout;
    Boolean screenHeightDiscovered = false;

    public SurfaceViewWrapper getLocalVideoView() {
        return smallSurfaceViewWrapper;
    }

    public SurfaceViewWrapper getRemoteVideoView() {
        return largeSurfaceViewWrapper;
    }

    public void endCall(String remoteOrLocal) {
        ((CallActivity2) getActivity()).endCall(remoteOrLocal);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        // Designate all the views
        View view = inflater.inflate(R.layout.video_call_screen, container, false);
        ImageButton endCallButton = view.findViewById(R.id.endVideoCallButton);
        ImageButton audioButton = view.findViewById(R.id.audioButton);
        ImageButton videoButton = view.findViewById(R.id.videoButton);
        buttonLayout = view.findViewById(R.id.buttonLayout);
        pipRenderer = view.findViewById(R.id.pip_video_view);
        fullscreenRenderer = view.findViewById(R.id.fullscreen_video_view);

        Intent intent = ((CallActivity2) getActivity()).getIntent();
        // Must add avatar, name, and ringing / time of call
        // Must add rotate camera button

        // Add buttons
        // Note to self, the mute status is tracked in the main call activity as well.
        audioButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!audioEnabled) {
                    audioEnabled = true;
                    audioButton.setBackgroundResource(R.drawable.baseline_mic_black_36dp);
                } else {
                    audioEnabled = false;
                    audioButton.setBackgroundResource(R.drawable.baseline_mic_off_black_36dp);
                }
                CallManager.getInstance().toggleAudioMute(audioEnabled);
            }
        });

        // There is no option to cut th video feed. Will do this later.
/*        videoButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((CallActivity2) getActivity()).onCameraSwitch();
            }
        });*/

        endCallButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CallManager.getInstance().localHangup();
            }
        });

        pipRenderer.init(CallManager.getInstance().rootEglBase.getEglBaseContext(), null);
        pipRenderer.setZOrderMediaOverlay(true);
        pipRenderer.setEnableHardwareScaler(true /* enabled */);

        fullscreenRenderer.init(CallManager.getInstance().rootEglBase.getEglBaseContext(), null);
        fullscreenRenderer.setScalingType(RendererCommon.ScalingType.SCALE_ASPECT_FILL);
        fullscreenRenderer.setEnableHardwareScaler(true /* enabled */);

        // Start with local feed in fullscreen and swap it to the pip when the call is connected.
        setSwappedFeeds(isSwappedFeeds /* isSwappedFeeds */);

        pipRenderer.setOnTouchListener(this);

        // String saveRemoteVideoToFile = intent.getStringExtra(Keys.EXTRA_SAVE_REMOTE_VIDEO_TO_FILE);

        // When saveRemoteVideoToFile is set we save the video from the remote to a file.
/*        if (saveRemoteVideoToFile != null) {
            int videoOutWidth = intent.getIntExtra(Keys.EXTRA_SAVE_REMOTE_VIDEO_TO_FILE_WIDTH, 0);
            int videoOutHeight = intent.getIntExtra(Keys.EXTRA_SAVE_REMOTE_VIDEO_TO_FILE_HEIGHT, 0);
            ((CallActivity2) getActivity()).onRecordActivated(saveRemoteVideoToFile, videoOutWidth, videoOutHeight);
        }*/

        ((CallActivity2) getActivity()).executeCreateCallModel();
        // Now we actually return the view as this method has to do.
        return view;
    }

    @Override
    public boolean onTouch(View view, MotionEvent event) {

        if (getActivity().getActionBar() != null) {
            actionBarHeight = getActivity().getActionBar().getHeight();
        }

        DisplayMetrics displayMetrics = new DisplayMetrics();
        // What is this line for?
        getActivity().getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        windowWidth = displayMetrics.widthPixels - pipRenderer.getWidth();
        if (!screenHeightDiscovered) {
            windowHeight = buttonLayout.getTop() - pipRenderer.getHeight();
            screenHeightDiscovered = true;
        }

        int width = view.getLayoutParams().width;
        int height = view.getLayoutParams().height;

        switch (event.getAction()) {

            case MotionEvent.ACTION_DOWN:

                thisTouchTime = System.currentTimeMillis();

                dX = view.getX() - event.getRawX();
                dY = view.getY() - event.getRawY();

                return true;

            case MotionEvent.ACTION_MOVE:

                if (width == windowWidth && height == windowHeight) {
                } else {
                    view.animate()
                            .x(event.getRawX() + dX)
                            .y(event.getRawY() + dY)
                            .setDuration(0)
                            .start();

                    if (event.getRawX() + dX > windowWidth - 20) {
                        view.animate()
                                .x(windowWidth - 20)
                                .setDuration(0)
                                .start();
                    }
                    if (event.getRawX() + dX < 0) {
                        view.animate()
                                .x(20)
                                .setDuration(0)
                                .start();
                    }
                    if (event.getRawY() + dY > windowHeight - 20) {
                        view.animate()
                                .y(windowHeight - 20)
                                .setDuration(0)
                                .start();
                    }
                    if (event.getRawY() + dY < 0) {
                        view.animate()
                                .y(20)
                                .setDuration(0)
                                .start();
                    }

                    return true;
                }
                return true;

            case MotionEvent.ACTION_UP:

                buttonHeldTime = System.currentTimeMillis() - thisTouchTime;
                if (buttonHeldTime < LONG_HOLD_TIMEOUT) {
                    setSwappedFeeds(!isSwappedFeeds);
                }

                int halfWindowWidth = windowWidth / 2;
                int halfWindowHeight = windowHeight / 2;

                if (event.getRawX() + dX > halfWindowWidth) {
                    view.animate()
                            .x(windowWidth - 20)
                            .setDuration(400)
                            .start();
                }
                else {
                    view.animate()
                            .x(20)
                            .setDuration(400)
                            .start();
                }
                if (event.getRawY() + dY > halfWindowHeight) {
                    view.animate()
                            .y(windowHeight - 20)
                            .setDuration(400)
                            .start();
                }
                else {
                    view.animate()
                            .y(20)
                            .setDuration(400)
                            .start();
                }

        }
        return true;
    }

    public void disconnect() {

        if (fullscreenRenderer != null) {
            fullscreenRenderer.release();
            fullscreenRenderer = null;
        }

        if (pipRenderer != null) {
            pipRenderer.release();
            pipRenderer = null;
        }
    }

    private void setSwappedFeeds(boolean isSwappedFeeds) {
        Logging.d(TAG, "setSwappedFeeds: " + isSwappedFeeds);
        this.isSwappedFeeds = isSwappedFeeds;
        largeSurfaceViewWrapper.setTarget(isSwappedFeeds ? pipRenderer : fullscreenRenderer);
        smallSurfaceViewWrapper.setTarget(isSwappedFeeds ? fullscreenRenderer : pipRenderer);
        fullscreenRenderer.setMirror(isSwappedFeeds);
        pipRenderer.setMirror(!isSwappedFeeds);
    }
}