package com.callsdk.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.bumptech.glide.Glide;
import com.callsdk.actualCore.CallManager;
import com.callsdk.actualCore.Config;
import com.callsdk.call_sdk_ui.R;

import java.lang.ref.WeakReference;

public class AudioCallFragment extends Fragment {

    protected TextView requestVideoCallText;
    protected LinearLayout outgoingRequestVideoCallView;
    protected LinearLayout incomingRequestVideoCallView;
    protected ImageButton cancelRequestButton;
    protected ImageButton declineRequestButton;
    protected ImageButton acceptRequestButton;
    protected boolean audioEnabled = true;
    protected String otherUserId;
    protected TextView usernameTextView;
    protected TextView timeTextView;
    protected CountUpTimer timer;
    protected ImageView otherUserAvatarView;
    protected WeakReference<CallActivity> activity;

    public AudioCallFragment (CallActivity activity) {
        this.activity = new WeakReference<CallActivity>(activity);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        // Designate all the views.
        View view = inflater.inflate(R.layout.audio_call_screen, container, false);
        ImageButton endCallButton = view.findViewById(R.id.endVideoCallButton);
        ImageButton audioButton = view.findViewById(R.id.audioButton);
        ImageButton videoButton = view.findViewById(R.id.videoButton);
        otherUserAvatarView = view.findViewById(R.id.otherUserAvatarView);
        usernameTextView = view.findViewById(R.id.usernameTextView);
        outgoingRequestVideoCallView = view.findViewById(R.id.outgoingRequestVideoCallView);
        incomingRequestVideoCallView = view.findViewById(R.id.incomingRequestVideoCallView);
        requestVideoCallText = view.findViewById(R.id.requestVideoCallText);
        cancelRequestButton = view.findViewById(R.id.cancelRequestButton);
        declineRequestButton = view.findViewById(R.id.decline_call_button);
        acceptRequestButton = view.findViewById(R.id.acceptRequestButton);
        timeTextView = view.findViewById(R.id.time_Text_View);

        // Make this disappear until the user clicks on the video button.
        outgoingRequestVideoCallView.setVisibility(View.GONE);
        // Make this go away until the user gets a request to switch to video call.
        incomingRequestVideoCallView.setVisibility(View.GONE);

        // Add buttons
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

        videoButton.setOnClickListener(v -> {
            if (outgoingRequestVideoCallView.getVisibility() == View.GONE) {
                outgoingRequestVideoCallView.setVisibility(View.VISIBLE);
                CallManager.getInstance().sendRequestToSwitchToVideoCall();
            }
        });

        cancelRequestButton.setOnClickListener(v -> {
            if (outgoingRequestVideoCallView.getVisibility() == View.VISIBLE) {
                outgoingRequestVideoCallView.setVisibility(View.GONE);
                CallManager.getInstance().cancelRequestForVideoCall();
            }
        });

        endCallButton.setOnClickListener(v -> {
            timer.cancel();
            CallManager.getInstance().localHangupTriggered();
        });

        // Once all the buttons are set, the method will start the call.
        Context context = this.getContext();
        activity.get().executeCreateCallModel(context, null);

        // Here the other user's username are avatar are displayed on the screen.
/*        if (otherUserId != null) {
            FirebaseUserDataRetrievalInterface firebaseUserDataRetrievalInterface = Config.getFirebaseUserDataRetrievalInterface();
            String otherUserName = firebaseUserDataRetrievalInterface.getUserName(otherUserId);
            usernameTextView.setText(otherUserName);
            String otherUserImageUri = firebaseUserDataRetrievalInterface.getUserAvatarURL(otherUserId);
            setUserImage(otherUserImageUri);
        }*/

        usernameTextView.setText(CallManager.getInstance().getOtherCallUser().getUsername());

        // This is the timer that is displayed on screen.
        startTimer();
        // Now we actually return the view as this method has to do.
        return view;
    }

    protected void setUserImage(@Nullable String otherUserImageUri) {
        if (otherUserImageUri != null) {
            // TODO: Must implement way for system to retrieve information.
            Glide.with(activity.get())
                    // TODO: Null Check
                    .load(otherUserImageUri)
                    .into(otherUserAvatarView);

            // I cannot find .dontAnimate(), or .override(), or .centgerCrop(), or .placeholder(), or .error() in the optional methods.
            // The BaseRequestOptions class is not found here.
            // Upgraded to 'com.github.bumptech.glide:glide:4.11.0' maybe it will work now?

            // imageView.setImageURI(Uri.parse(otherUserImageUri));
        }
        else {
            otherUserAvatarView.setImageResource(Config.getDefaultProfilePlaceholder());
        }
    }

    // The count up timer is a derivation of the countdown timer class.
    protected void startTimer() {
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

    // If the other user requests that a video call be started, this method will be triggered.
    // This user will have the option of accepting or declining the switch to the video call.
    protected void onRequestVideoCallReceived() {
        if (incomingRequestVideoCallView.getVisibility() == View.GONE) {
            incomingRequestVideoCallView.setVisibility(View.VISIBLE);

            // Do we need to set these listeners each time or only once?
            declineRequestButton.setOnClickListener(v -> {
                if (incomingRequestVideoCallView.getVisibility() == View.VISIBLE) {
                    incomingRequestVideoCallView.setVisibility(View.GONE);
                    CallManager.getInstance().videoCallRequestDeclined();
                }
            });

            acceptRequestButton.setOnClickListener(v -> {
                timer.cancel();
                CallManager.getInstance().acceptCall();
                activity.get().setInitiator(false);
                activity.get().setCallType(1);
                FragmentManager fm = getActivity().getSupportFragmentManager();
                FragmentTransaction transaction = fm.beginTransaction();
                VideoCallFragment videoCallFragment = new VideoCallFragment(activity);
                transaction.replace(R.id.call_variant_fragment, videoCallFragment);
                activity.get().setCallFragment(videoCallFragment);
                videoCallFragment.setOtherUserId(otherUserId);
                transaction.commit();
            });
        }
    }

    // This method is triggered if this user has asked the other user for a video call and the other user rejected it.
    protected void onRequestVideoCallDenied() {
        if (outgoingRequestVideoCallView.getVisibility() == View.VISIBLE) {
            outgoingRequestVideoCallView.setVisibility(View.GONE);
            Toast.makeText(getContext(), getString(R.string.request_declined_message), Toast.LENGTH_LONG).show();
        }
    }

    // This method is triggered when this user makes a request to start a video call and then cancels that request.
    protected void onRequestForVideoCallCancelled() {
        if (incomingRequestVideoCallView.getVisibility() == View.VISIBLE) {
            incomingRequestVideoCallView.setVisibility(View.GONE);
            Toast.makeText(getContext(), getString(R.string.request_cancelled_message), Toast.LENGTH_LONG).show();
        }
    }

    protected void setOtherUserId(String otherUserId) {
        this.otherUserId = otherUserId;
    }

    protected void cancelTimer() {
        timer.cancel();
    }
}
