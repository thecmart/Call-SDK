package com.callsdk.ui;

import android.content.Context;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.callsdk.actualCore.CallDelegate;
import com.callsdk.actualCore.CallManager;
import com.callsdk.actualCore.Config;
import com.callsdk.actualUI.SurfaceViewWrapper;
import com.callsdk.call_sdk_ui.R;

import org.webrtc.Logging;
import org.webrtc.RendererCommon;
import org.webrtc.SurfaceViewRenderer;

import java.lang.ref.WeakReference;

public class VideoCallFragment extends Fragment implements View.OnTouchListener, CallDelegate {

    // These variables are for the small window to be moved around.
    protected float dX, dY;
    protected Integer windowWidth;
    protected Integer windowHeight;
    protected Integer actionBarHeight = 0;
    private long LONG_HOLD_TIMEOUT = ViewConfiguration.getLongPressTimeout();
    private long thisTouchTime;
    private long buttonHeldTime;
    protected Boolean screenHeightDiscovered = false;
    protected String otherUserId;
    protected TextView usernameTextView;

    // These are the small and large video views, respectively.
    protected SurfaceViewRenderer pipRenderer;
    protected SurfaceViewRenderer fullscreenRenderer;

    // These are the wrappers of the SurfaceViewRenderers
    protected final SurfaceViewWrapper largeSurfaceViewWrapper = new SurfaceViewWrapper();
    protected final SurfaceViewWrapper smallSurfaceViewWrapper = new SurfaceViewWrapper();

    protected boolean audioEnabled = true;
    protected boolean isSwappedFeeds = false;

    public static final String TAG = "CallRTCClient_VIDEO";

    protected LinearLayout buttonLayout;
    protected TextView timeTextView;
    protected CountUpTimer timer;

    protected WeakReference<CallActivity> activity;

    public VideoCallFragment (CallActivity activity) {
        this.activity = new WeakReference<CallActivity>(activity);
    }

    public VideoCallFragment (WeakReference<CallActivity> activity) {
        this.activity = activity;
    }

    // These methods are from the interface.
    public SurfaceViewWrapper getSmallVideoView() {
        return smallSurfaceViewWrapper;
    }

    public SurfaceViewWrapper getLargeVideoView() {
        return largeSurfaceViewWrapper;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        // Designate all the views.
        View view = inflater.inflate(R.layout.video_call_screen, container, false);
        ImageButton endCallButton = view.findViewById(R.id.endVideoCallButton);
        ImageButton audioButton = view.findViewById(R.id.audioButton);
        ImageButton videoButton = view.findViewById(R.id.videoButton);
        buttonLayout = view.findViewById(R.id.buttonLayout);
        pipRenderer = view.findViewById(R.id.pip_video_view);
        fullscreenRenderer = view.findViewById(R.id.fullscreen_video_view);
        timeTextView = view.findViewById(R.id.time_Text_View);
        usernameTextView = view.findViewById(R.id.usernameTextView);

        // Designate all the buttons.
        audioButton.setOnClickListener(v -> {
            if (!audioEnabled) {
                audioEnabled = true;
                audioButton.setBackgroundResource(R.drawable.baseline_mic_black_36dp);
            } else {
                audioEnabled = false;
                audioButton.setBackgroundResource(R.drawable.baseline_mic_off_black_36dp);
            }
            CallManager.getInstance().toggleAudioMute(audioEnabled);
        });

        videoButton.setOnClickListener(v -> CallManager.getInstance().switchCamera());

        endCallButton.setOnClickListener(v -> CallManager.getInstance().localHangupTriggered());

        // The pipRenderer and fullscreenRenderer are the small and large windows for the local and
        // remote video views, respectively.
        pipRenderer.init(CallManager.getInstance().getRootEglBase().getEglBaseContext(), null);
        pipRenderer.setZOrderMediaOverlay(true);
        pipRenderer.setEnableHardwareScaler(true /* enabled */);

        fullscreenRenderer.init(CallManager.getInstance().getRootEglBase().getEglBaseContext(), null);
        fullscreenRenderer.setScalingType(RendererCommon.ScalingType.SCALE_ASPECT_FILL);
        fullscreenRenderer.setEnableHardwareScaler(true /* enabled */);

        // This method allows for the feeds to be switched between the renderers.
        setSwappedFeeds(isSwappedFeeds);

        // The smaller screen can be moved around the larger screen via this onTouchListener.
        pipRenderer.setOnTouchListener(this);
        Context context = this.getContext();
        // Now the command is sent to the CallModel to start the call.
        // TODO: How can this create a null pointer exception?
        activity.get().executeCreateCallModel(context, this);

        // The name of the other user is displayed on the screen here.

        usernameTextView.setText(CallManager.getInstance().getOtherCallUser().getUsername());
        // usernameTextView.setText(CallManager.getInstance().getOtherCallUser().username);
/*        if (otherUserId != null) {
            FirebaseUserDataRetrievalInterface firebaseUserDataRetrievalInterface = Config.getFirebaseUserDataRetrievalInterface();
            String otherUserName = firebaseUserDataRetrievalInterface.getUserName(otherUserId);
            usernameTextView.setText(otherUserName);
        }*/

        startTimer();
        // Now we actually return the view as this method has to do.
        return view;
    }

    // The time the call has gone on for is displayed here.
    private void startTimer() {
        timer = new CountUpTimer(Config.getCallTimeoutTime()) {
            public void onTick(String time) {
                timeTextView.setText(time);
            }

            @Override
            public void onTimerFinished() {
                startTimer();
            }
        };

        timer.start();
    }

    // This controls how the small window is moved around the screen.
    @Override
    public boolean onTouch(View view, MotionEvent event) {

        // TODO: How can getActivity() here be null?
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

    // If the user wants to put the video of the other caller into the small window and have his/her
    // video in the large window, or reverse that setup.
    private void setSwappedFeeds(boolean isSwappedFeeds) {
        Logging.d(TAG, Config.getContext().getString(R.string.set_swapped_feeds) + isSwappedFeeds);
        this.isSwappedFeeds = isSwappedFeeds;
        largeSurfaceViewWrapper.setTarget(isSwappedFeeds ? pipRenderer : fullscreenRenderer);
        smallSurfaceViewWrapper.setTarget(isSwappedFeeds ? fullscreenRenderer : pipRenderer);
        fullscreenRenderer.setMirror(isSwappedFeeds);
        pipRenderer.setMirror(!isSwappedFeeds);
    }

    public void setOtherUserId(String otherUserId) {
        this.otherUserId = otherUserId;
    }

    protected void cancelTimer() {
        timer.cancel();
    }

    protected void releasePipRenderer() {
        pipRenderer.release();
    }
}