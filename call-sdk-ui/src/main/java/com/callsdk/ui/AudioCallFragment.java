package com.callsdk.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.webrtc.call_sdk_ui.R;

public class AudioCallFragment extends Fragment implements CallDelegate {

    LinearLayout buttonLayout;
    LinearLayout requestVideoCall;
    TextView requestVideoCallText;
    LinearLayout outgoingRequestVideoCallView;
    LinearLayout incomingRequestVideoCallView;
    ImageButton cancelRequestButton;
    ImageButton declineRequestButton;
    ImageButton acceptRequestButton;
    Button button;
    private boolean audioEnabled = true;
    public String otherUserName;
    private TextView usernameTextView;
    public static final long timeoutTime = 3600000;
    TextView timeTextView;
    CountUpTimer timer;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    // DO NOT LOOK AT THIS CLASS YET! I AM STILL CLEANING IT UP!!!

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        // Designate all the views.
        View view = inflater.inflate(R.layout.audio_call_screen, container, false);
        ImageButton endCallButton = view.findViewById(R.id.endVideoCallButton);
        ImageButton audioButton = view.findViewById(R.id.audioButton);
        ImageButton videoButton = view.findViewById(R.id.videoButton);
        LinearLayout buttonLayout = view.findViewById(R.id.buttonLayout);
        usernameTextView = view.findViewById(R.id.usernameTextView);
        outgoingRequestVideoCallView = view.findViewById(R.id.outgoingRequestVideoCallView);
        incomingRequestVideoCallView = view.findViewById(R.id.incomingRequestVideoCallView);
        requestVideoCallText = view.findViewById(R.id.requestVideoCallText);
        cancelRequestButton = view.findViewById(R.id.cancelRequestButton);
        declineRequestButton = view.findViewById(R.id.decline_call_button);
        acceptRequestButton = view.findViewById(R.id.acceptRequestButton);
        button = view.findViewById(R.id.button);
        timeTextView = view.findViewById(R.id.time_Text_View);

        // Make this disappear until the user clicks on the video button.
        outgoingRequestVideoCallView.setVisibility(View.GONE);
        // Make this go away until the user gets a request to switch to video call.
        incomingRequestVideoCallView.setVisibility(View.GONE);
        button.setVisibility(View.GONE);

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
                    // Execute the request to the other user to start video call.
                }
            }
        });

        cancelRequestButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (outgoingRequestVideoCallView.getVisibility() == View.VISIBLE) {
                    outgoingRequestVideoCallView.setVisibility(View.GONE);
                    // Cancel video call request here.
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

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                timer.cancel();
                onRequestForVideoCallAccepted();
            }
        });

        ((CallActivity) getActivity()).executeCreateCallModel();

        if (otherUserName != null) {
            usernameTextView.setText(otherUserName);
        }

        startTimer();
        // Now we actually return the view as this method has to do.
        return view;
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
            button.setVisibility(View.VISIBLE);

            // Do we need to set these listeners each time or only once?
            declineRequestButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (incomingRequestVideoCallView.getVisibility() == View.VISIBLE) {
                        incomingRequestVideoCallView.setVisibility(View.GONE);
                        // Send decline message here.
                    }
                }
            });

            acceptRequestButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onRequestForVideoCallAccepted();
                    // Send message to other user that we are switching to video call.
                }
            });

        }
    }

    public void onDeclineVideoCallReceived() {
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

    public void onRequestForVideoCallAccepted() {
        // Switch to video call here.
        timer.cancel();
        FragmentManager fm = getActivity().getSupportFragmentManager();
        FragmentTransaction transaction = fm.beginTransaction();
        Fragment videoCallFragment = new com.callsdk.ui.VideoCallFragment();
        transaction.replace(R.id.call_variant_fragment, videoCallFragment);
        transaction.commit();
    }

    @Override
    public SurfaceViewWrapper getLocalVideoView() {
        return null;
    }

    @Override
    public SurfaceViewWrapper getRemoteVideoView() {
        return null;
    }

    public void setOtherUserName(String otherUserName) {
        this.otherUserName = otherUserName;
    }

    public void cancelTimer() {
        timer.cancel();
    }
}
