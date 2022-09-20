package com.callsdk.ui;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.callsdk.actualCore.ActivityMessageReceiver;
import com.callsdk.actualCore.CallDelegate;
import com.callsdk.actualCore.CallManager;
import com.callsdk.actualCore.CallModel;
import com.callsdk.actualCore.InternalMessage;
import com.callsdk.actualCore.Keys;
import com.callsdk.call_sdk_ui.R;

import java.util.Map;

public class CallActivity extends FragmentActivity implements ActivityMessageReceiver {

    // Does it matter if these are called "public" or not?
    protected FragmentManager fm;
    protected FragmentTransaction transaction;
    protected VideoCallFragment videoCallFragment;
    protected AudioCallFragment audioCallFragment;
    protected CallModel callModel;
    protected Context context;
    protected Integer callType;
    protected Fragment callFragment;
    protected String otherUserId;
    protected Boolean initiator;

    public Fragment getCallFragment() {
        return callFragment;
    }

    public void setCallFragment(Fragment callFragment) {
        this.callFragment = callFragment;
    }

    public Boolean getInitiator() {
        return initiator;
    }

    public void setInitiator(Boolean initiator) {
        this.initiator = initiator;
    }

    public Integer getCallType() {
        return callType;
    }

    public void setCallType(Integer callType) {
        this.callType = callType;
    }

    // This class holds the fragments of either the Audio or Video call.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Register this activity with the CallManager so the messages from the CallManager will be sent here.
        CallManager.getInstance().setCurrentActivity(this);

        // Organise the appropriate fragment here.
        fm = getSupportFragmentManager();
        transaction = fm.beginTransaction();
        context = getApplicationContext();

        // Extract data from intent. What kind of call is it, who is the other user and did you or
        // the other user initiate this call. We make these class variables because we ill need them
        // later.
        Intent intent = getIntent();
        setContentView(R.layout.new_activity_call);
        Integer callType = intent.getIntExtra(Keys.CALL_TYPE, 3);
        this.callType = callType;
        String otherUserId = CallManager.getInstance().getOtherCallUser().getUid();
        this.otherUserId = otherUserId;
        Boolean initiator = intent.getBooleanExtra(Keys.INITIATOR, false);
        this.initiator = initiator;

        // Switch between call type 1 video call, or 2 audio call.
        switch (callType) {
            case 1:
                VideoCallFragment videoCallFragment = new VideoCallFragment(this);
                transaction.replace(R.id.call_variant_fragment, videoCallFragment);
                videoCallFragment.setOtherUserId(otherUserId);
                this.videoCallFragment = videoCallFragment;
                transaction.commit();
                callFragment = videoCallFragment;
                break;
            case 2:
                AudioCallFragment audioCallFragment = new AudioCallFragment(this);
                transaction.replace(R.id.call_variant_fragment, audioCallFragment);
                audioCallFragment.setOtherUserId(otherUserId);
                this.audioCallFragment = audioCallFragment;
                transaction.commit();
                callFragment = audioCallFragment;
                break;
            case 3:
                Toast.makeText(this, getString(R.string.internal_error), Toast.LENGTH_LONG).show();
                break;
        }
    }

    // This is triggered when you start a call.
    protected void executeCreateCallModel(Context context, @Nullable CallDelegate callDelegate) {
        callModel = new CallModel(callType, otherUserId, initiator, context, callDelegate);
    }

    // Here the messages from the Call Manager are processed.
    @Override
    public void messageFromCallManager(InternalMessage internalMessageEnum, Map<String, Object> map) {
        if (internalMessageEnum == InternalMessage.Disconnect_With_Remote_Error) {
            cancelTimer();
            displayCallEndedMessage(getString(R.string.call_ended_by_other_user_because_of_error));
/*            Intent intent = new Intent(CallActivity.this, Config.getConnectActivity());
            intent.putExtra(Keys.HANGUP, Keys.DISCONNECT_WITH_REMOTE_ERROR);
            cancelTimer();
            startActivity(intent);*/
        }
        else if (internalMessageEnum == InternalMessage.Disconnect_With_Local_Error) {
            cancelTimer();
            displayCallEndedMessage(getString(R.string.call_ended_because_of_error));
/*            Intent intent = new Intent(CallActivity.this, Config.getConnectActivity());
            intent.putExtra(Keys.HANGUP, Keys.DISCONNECT_WITH_LOCAL_ERROR);
            cancelTimer();
            startActivity(intent);*/
        }
        else if (internalMessageEnum == InternalMessage.Remote_Hangup) {
            cancelTimer();
            displayCallEndedMessage(getString(R.string.call_remotely_ended));
/*            Intent intent = new Intent(CallActivity.this, Config.getConnectActivity());
            intent.putExtra(Keys.HANGUP, Keys.REMOTE_HANGUP);
            startActivity(intent);*/
        }
        else if (internalMessageEnum == InternalMessage.Local_Hangup) {
            cancelTimer();
            displayCallEndedMessage(getString(R.string.call_locally_ended));
        }
        else if (internalMessageEnum == InternalMessage.Request_To_Switch_To_Video_Call) {
            AudioCallFragment audioCallFragment = (AudioCallFragment) callFragment;
            audioCallFragment.onRequestVideoCallReceived();
        }
        else if (internalMessageEnum == InternalMessage.Request_To_Video_Call_Denied) {
            AudioCallFragment audioCallFragment = (AudioCallFragment) callFragment;
            audioCallFragment.onRequestVideoCallDenied();
        }
        else if (internalMessageEnum == InternalMessage.Request_To_Video_Call_Cancelled) {
            audioCallFragment.onRequestForVideoCallCancelled();
        }
        else if (internalMessageEnum == InternalMessage.Other_User_Ready) {
            callType = 1;
            initiator = true;
            FragmentTransaction transaction = fm.beginTransaction();
            VideoCallFragment videoCallFragment = new VideoCallFragment(this);
            transaction.replace(R.id.call_variant_fragment, videoCallFragment);
            videoCallFragment.setOtherUserId(otherUserId);
            callFragment = videoCallFragment;
            transaction.commit();
        }
        else if (internalMessageEnum == InternalMessage.Connection_Failure) {
            displayCallEndedMessage(getString(R.string.connection_failure));
        }
    }

    // When the call is ended, the timer must be directly ended as well.
    protected void cancelTimer() {
        if (callFragment instanceof VideoCallFragment) {
            VideoCallFragment videoCallFragment = (VideoCallFragment) callFragment;
            videoCallFragment.cancelTimer();
        }
        else {
            AudioCallFragment audioCallFragment = (AudioCallFragment) callFragment;
            audioCallFragment.cancelTimer();
        }
    }

    protected void displayCallEndedMessage(String message) {

        new AlertDialog.Builder(this)
                .setTitle(getText(R.string.call_ended))
                .setMessage(message)
                .setCancelable(false)
                .setNeutralButton(R.string.hangup,
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int id) {
                                if (callType == 1) {
                                    videoCallFragment.releasePipRenderer();
                                }
                                finish();
                            }
                        })
                .create()
                .show();
    }
}