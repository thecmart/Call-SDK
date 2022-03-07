package com.callsdk.ui;

import static com.callsdk.ui.VideoCallFragment.TAG;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.webrtc.call_sdk_ui.R;

import org.webrtc.SurfaceViewRenderer;

import java.util.Map;

public class CallActivity extends FragmentActivity implements ActivityMessageInterface {

    // Does it matter if these are called "public" or not?
    FragmentManager fm;
    FragmentTransaction transaction;
    public VideoCallFragment videoCallFragment;
    public AudioCallFragment audioCallFragment;
    public SurfaceViewRenderer pipRenderer;
    public SurfaceViewRenderer fullscreenRenderer;
    public CallModel callModel;
    public Context context;
    public Integer callType;
    public Fragment callFragment;
    public String otherUserId;
    public Boolean initiator;

    // request codes
    // used to check for permission below.
    private int CAMERA_PERMISSION_CODE = 0;

    // This class holds the fragments of either the Audio or Video call
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // I should really move this to the login screen. Will do that later.
        checkPermissions();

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
        Integer callType = intent.getIntExtra(com.callsdk.ui.Keys.CALL_TYPE, 3);
        this.callType = callType;
        String otherUserId = intent.getStringExtra(com.callsdk.ui.Keys.OTHER_USER);
        this.otherUserId = otherUserId;
        Boolean initiator = intent.getBooleanExtra(com.callsdk.ui.Keys.INITIATOR, false);
        this.initiator = initiator;

        // Switch between call type 1 video call, or 2 audio call.
        switch (callType) {
            case 1:
                VideoCallFragment videoCallFragment = new com.callsdk.ui.VideoCallFragment();
                transaction.replace(R.id.call_variant_fragment, videoCallFragment);
                videoCallFragment.setOtherUserId(otherUserId);
                this.videoCallFragment = videoCallFragment;
                transaction.commit();
                callFragment = videoCallFragment;
                break;
            case 2:
                AudioCallFragment audioCallFragment = new com.callsdk.ui.AudioCallFragment();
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
    protected void executeCreateCallModel() {
        callModel = new CallModel(callType, otherUserId, initiator, this);
    }

    // This is called from the video and audio call fragments, and triggers the hangup in the Call Manager.
    public void onCallHangUp() {
        CallManager.getInstance().remoteHangupTriggered();
    }

    // This method is triggered after the Call Manager has finished ending the call. The Call Manager
    // triggers the end call method in the active fragment via the delegate, which then triggers this.
    // Remote or local means who ended the call, this user or the other user.
    public void endCall(String remoteOrLocal) {
        Intent intent = new Intent(CallActivity.this, ConnectActivity.class);
        intent.putExtra(Keys.HANGUP, remoteOrLocal);
        startActivity(intent);
    }

    // This is triggered when there is an error in the Call manager.
    public void disconnectWithErrorMessage(String string) {
        new AlertDialog.Builder(this)
                .setTitle(getText(R.string.channel_error_title))
                .setMessage(string)
                .setCancelable(false)
                .setNeutralButton(R.string.ok,
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int id) {
                                dialog.cancel();
                                // Note to self, I need to send a message to the other user here saying that the other user had an error and that is why the call ended.
                                CallManager.getInstance().localHangupTriggered();
                            }
                        })
                .create()
                .show();
    }

    // The build version should not be less than 23 anyway.
    private void checkPermissions() {
        if(Build.VERSION.SDK_INT >= 23)
        {
            if(ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_DENIED  ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.MODIFY_AUDIO_SETTINGS) == PackageManager.PERMISSION_DENIED  ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_DENIED)
                requestPermissions(new String[]{Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO, Manifest.permission.MODIFY_AUDIO_SETTINGS}, CAMERA_PERMISSION_CODE);
        }
    }

    // This is the result of the check permission above. Permission request code is 0, at the top of the class.
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == CAMERA_PERMISSION_CODE){
            if(ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_DENIED  ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_DENIED  ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.MODIFY_AUDIO_SETTINGS) == PackageManager.PERMISSION_DENIED)
                Log.d(TAG, "A permission is missing.");
                finish();
        }
    }

    @Override
    public void messageFromCallManager(Enum<InternalMessageType> internalMessageTypeEnum, Map<String, Object> map) {
        if (internalMessageTypeEnum == InternalMessageType.Disconnect_With_Remote_Error) {
            Intent intent = new Intent(CallActivity.this, ConnectActivity.class);
            intent.putExtra(Keys.HANGUP, Keys.DISCONNECT_WITH_REMOTE_ERROR);
            cancelTimer();
            startActivity(intent);
        }
        else if (internalMessageTypeEnum == InternalMessageType.Disconnect_With_Local_Error) {
            Intent intent = new Intent(CallActivity.this, ConnectActivity.class);
            intent.putExtra(Keys.HANGUP, Keys.DISCONNECT_WITH_LOCAL_ERROR);
            cancelTimer();
            startActivity(intent);
        }
        else if (internalMessageTypeEnum == InternalMessageType.Remote_Hangup) {
            Intent intent = new Intent(CallActivity.this, ConnectActivity.class);
            intent.putExtra(Keys.HANGUP, Keys.REMOTE_HANGUP);
            cancelTimer();
            startActivity(intent);
        }
        else if (internalMessageTypeEnum == InternalMessageType.Local_Hangup) {
            Intent intent = new Intent(CallActivity.this, ConnectActivity.class);
            intent.putExtra(Keys.HANGUP, Keys.LOCAL_HANGUP);
            cancelTimer();
            startActivity(intent);
        }
        else if (internalMessageTypeEnum == InternalMessageType.Request_To_Switch_To_Video_Call) {
            AudioCallFragment audioCallFragment = (AudioCallFragment) callFragment;
            audioCallFragment.onRequestVideoCallReceived();
        }
        else if (internalMessageTypeEnum == InternalMessageType.Request_To_Video_Call_Denied) {
            AudioCallFragment audioCallFragment = (AudioCallFragment) callFragment;
            audioCallFragment.onRequestVideoCallDenied();
        }
        else if (internalMessageTypeEnum == InternalMessageType.Request_To_Video_Call_Cancelled) {
            audioCallFragment.onRequestForVideoCallCancelled();
        }
        else if (internalMessageTypeEnum == InternalMessageType.Other_User_Ready) {
            callType = 1;
            initiator = true;
            FragmentTransaction transaction = fm.beginTransaction();
            Fragment videoCallFragment = new com.callsdk.ui.VideoCallFragment();
            transaction.replace(R.id.call_variant_fragment, videoCallFragment);
            callFragment = videoCallFragment;
            transaction.commit();
        }
    }

    private void cancelTimer() {
        if (callFragment instanceof VideoCallFragment) {
            VideoCallFragment videoCallFragment = (VideoCallFragment) callFragment;
            videoCallFragment.cancelTimer();
        }
        else {
            AudioCallFragment audioCallFragment = (AudioCallFragment) callFragment;
            audioCallFragment.cancelTimer();
        }
    }
}