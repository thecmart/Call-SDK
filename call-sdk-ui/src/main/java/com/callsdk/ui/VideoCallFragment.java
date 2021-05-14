package com.callsdk.ui;

import android.app.Activity;
import android.content.res.Resources;
import android.media.Image;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.webrtc.call_sdk_ui.R;

//import org.appspot.apprtc.AppRTCAudioManager.AudioDevice;
//import org.appspot.apprtc.AppRTCAudioManager.AudioManagerEvents;

import com.callsdk.appspot.AppRTCAudioManager.AudioDevice;
import com.callsdk.appspot.AppRTCAudioManager.AudioManagerEvents;

//import org.appspot.apprtc.AppRTCClient.RoomConnectionParameters;
//import org.appspot.apprtc.AppRTCClient.SignalingParameters;

import com.callsdk.appspot.AppRTCClient.RoomConnectionParameters;
import com.callsdk.appspot.AppRTCClient.SignalingParameters;

//import org.appspot.apprtc.PeerConnectionClient.DataChannelParameters;
//import org.appspot.apprtc.PeerConnectionClient.PeerConnectionParameters;

import com.callsdk.appspot.PeerConnectionClient.DataChannelParameters;
import com.callsdk.appspot.PeerConnectionClient.PeerConnectionParameters;

import org.webrtc.Camera1Enumerator;
import org.webrtc.Camera2Enumerator;
import org.webrtc.CameraEnumerator;
import org.webrtc.FileVideoCapturer;
import org.webrtc.IceCandidate;
import org.webrtc.Logging;
import org.webrtc.PeerConnectionFactory;
import org.webrtc.RendererCommon.ScalingType;
import org.webrtc.ScreenCapturerAndroid;
import org.webrtc.SessionDescription;
import org.webrtc.StatsReport;
import org.webrtc.SurfaceViewRenderer;
import org.webrtc.VideoCapturer;
import org.webrtc.VideoFileRenderer;
import org.webrtc.VideoFrame;
// import org.webrtc.VideoRenderer; Do not know what happened to the VideoRenderer. Was replaced by VideoSink? Then why are they both in there?
import org.webrtc.VideoSink;
import org.webrtc.EglRenderer;

public class VideoCallFragment extends Fragment implements View.OnTouchListener {

    float dX, dY;
    Boolean mute = false;
    Boolean blockVideo = false;
    Integer windowWidth;
    Integer windowHeight;
    Integer actionBarHeight = 0;
    View selfImage;

    LinearLayout buttonLayout;
    Boolean screenHeightDiscovered = false;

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
        selfImage = view.findViewById(R.id.selfImage);
        // Must add avatar, name, and ringing / time of call
        // Must add rotate camera button

        // Add buttons
        audioButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!mute) {
                    audioButton.setBackgroundResource(R.drawable.baseline_mic_off_black_36dp);
                    mute = true;
                } else {
                    audioButton.setBackgroundResource(R.drawable.baseline_mic_black_36dp);
                    mute = false;
                }
            }
        });

        videoButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!blockVideo) {
                    videoButton.setBackgroundResource(R.drawable.baseline_videocam_off_black_36dp);
                    blockVideo = true;
                } else {
                    videoButton.setBackgroundResource(R.drawable.baseline_videocam_black_36dp);
                    blockVideo = false;
                }
            }
        });

        endCallButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getActivity().onBackPressed();
            }
            // Must end the actual activity here, not just go back.
        });

        selfImage.setOnTouchListener(this);
        selfImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Must switch views with the main screen here.
            }
        });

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
        windowWidth = displayMetrics.widthPixels - selfImage.getWidth();
        if (!screenHeightDiscovered) {
            windowHeight = buttonLayout.getTop() - selfImage.getHeight();
            screenHeightDiscovered = true;
        }

        int width = view.getLayoutParams().width;
        int height = view.getLayoutParams().height;

        switch (event.getAction()) {

            case MotionEvent.ACTION_DOWN:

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
}
