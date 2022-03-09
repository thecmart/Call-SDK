package com.callsdk.ui;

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
import com.webrtc.call_sdk_ui.R;

public class AudioCallFragment extends Fragment implements CallDelegate {

    TextView requestVideoCallText;
    LinearLayout outgoingRequestVideoCallView;
    LinearLayout incomingRequestVideoCallView;
    ImageButton cancelRequestButton;
    ImageButton declineRequestButton;
    ImageButton acceptRequestButton;
    private boolean audioEnabled = true;
    public String otherUserId;
    private TextView usernameTextView;
    public static final long timeoutTime = 3600000;
    TextView timeTextView;
    CountUpTimer timer;
    ImageView imageView;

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
        imageView = view.findViewById(R.id.imageView);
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

        videoButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (outgoingRequestVideoCallView.getVisibility() == View.GONE) {
                    outgoingRequestVideoCallView.setVisibility(View.VISIBLE);
                    CallManager.getInstance().sendRequestToSwitchToVideoCall();
                }
            }
        });

        cancelRequestButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (outgoingRequestVideoCallView.getVisibility() == View.VISIBLE) {
                    outgoingRequestVideoCallView.setVisibility(View.GONE);
                    CallManager.getInstance().cancelRequestForVideoCall();
                }
            }
        });

        endCallButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                timer.cancel();
                CallManager.getInstance().localHangupTriggered();
            }
        });

        ((CallActivity) getActivity()).executeCreateCallModel();

        if (otherUserId != null) {
            FirebaseUserDataRetrievalInterface firebaseUserDataRetrievalInterface = Config.getFirebaseUserDataRetrievalInterface();
            String otherUserName = firebaseUserDataRetrievalInterface.getUserName(otherUserId);
            usernameTextView.setText(otherUserName);
            String otherUserImageUri = firebaseUserDataRetrievalInterface.getUserAvatarURL(otherUserId);
            setUserImage(otherUserImageUri);
        }

        startTimer();
        // Now we actually return the view as this method has to do.
        return view;
    }

    protected void setUserImage(@Nullable String otherUserImageUri) {
        if (otherUserImageUri != null) {
            Glide.with(((CallActivity) getActivity()))
                    .load(otherUserImageUri)
                    .into(imageView);

            // I cannot find .dontAnimate(), or .override(), or .centgerCrop(), or .placeholder(), or .error() in the optional methods.
            // The BaseRequestOptions class is not found here.
            // Upgraded to 'com.github.bumptech.glide:glide:4.11.0' maybe it will work now?

            // imageView.setImageURI(Uri.parse(otherUserImageUri));
        }
        else {
            imageView.setImageResource(Config.getDefaultProfilePlaceholder());
        }
    }

    private void startTimer() {
        timer = new CountUpTimer(timeoutTime) {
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

    public void onRequestVideoCallReceived() {
        if (incomingRequestVideoCallView.getVisibility() == View.GONE) {
            incomingRequestVideoCallView.setVisibility(View.VISIBLE);

            // Do we need to set these listeners each time or only once?
            declineRequestButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (incomingRequestVideoCallView.getVisibility() == View.VISIBLE) {
                        incomingRequestVideoCallView.setVisibility(View.GONE);
                        CallManager.getInstance().videoCallRequestDeclined();
                    }
                }
            });

            acceptRequestButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    timer.cancel();
                    CallManager.getInstance().acceptCall();
                    ((CallActivity) getActivity()).initiator = false;
                    ((CallActivity) getActivity()).callType = 1;
                    FragmentManager fm = getActivity().getSupportFragmentManager();
                    FragmentTransaction transaction = fm.beginTransaction();
                    Fragment videoCallFragment = new com.callsdk.ui.VideoCallFragment();
                    transaction.replace(R.id.call_variant_fragment, videoCallFragment);
                    ((CallActivity) getActivity()).callFragment = videoCallFragment;
                    transaction.commit();
                }
            });
        }
    }

    public void onRequestVideoCallDenied() {
        if (outgoingRequestVideoCallView.getVisibility() == View.VISIBLE) {
            outgoingRequestVideoCallView.setVisibility(View.GONE);
            Toast.makeText(getContext(), getString(R.string.request_declined_message), Toast.LENGTH_LONG).show();
        }
    }

    public void onRequestForVideoCallCancelled() {
        if (incomingRequestVideoCallView.getVisibility() == View.VISIBLE) {
            incomingRequestVideoCallView.setVisibility(View.GONE);
            Toast.makeText(getContext(), getString(R.string.request_cancelled_message), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public SurfaceViewWrapper getLocalVideoView() {
        return null;
    }

    @Override
    public SurfaceViewWrapper getRemoteVideoView() {
        return null;
    }

    public void setOtherUserId(String otherUserId) {
        this.otherUserId = otherUserId;
    }

    public void cancelTimer() {
        timer.cancel();
    }
}
