package com.callsdk.ui;

import static com.callsdk.ui.VideoCallFragment.TAG;

import android.Manifest;
import android.app.Activity;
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

import java.lang.ref.WeakReference;

public class CallActivity2 extends FragmentActivity {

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
    private WeakReference<Activity> connectActivityWearReference;

    //request codes
    private int CAMERA_PERMISSION_CODE = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getApplicationContext();

        checkPermissions();

        fm = getSupportFragmentManager();
        transaction = fm.beginTransaction();
        context = getApplicationContext();

        // Extract data from intent.
        Intent intent = getIntent();
        setContentView(R.layout.new_activity_call);
        Integer callType = intent.getIntExtra(com.callsdk.ui.Keys.CALL_TYPE, 3);
        this.callType = callType;
        String otherUserId = intent.getStringExtra(com.callsdk.ui.Keys.OTHER_USER);
        this.otherUserId = otherUserId;
        Boolean initiator = intent.getBooleanExtra(com.callsdk.ui.Keys.INITIATOR, false);
        this.initiator = initiator;

        switch (callType) {
            case 1:
                VideoCallFragment videoCallFragment = new com.callsdk.ui.VideoCallFragment();
                transaction.replace(R.id.call_variant_fragment, videoCallFragment);
                this.videoCallFragment = videoCallFragment;
                transaction.commit();
                callFragment = videoCallFragment;
                break;
            case 2:
                AudioCallFragment audioCallFragment = new com.callsdk.ui.AudioCallFragment();
                transaction.replace(R.id.call_variant_fragment, audioCallFragment);
                this.audioCallFragment = audioCallFragment;
                transaction.commit();
                callFragment = audioCallFragment;
                break;
            case 3:
                Toast.makeText(this, getString(R.string.internal_error), Toast.LENGTH_LONG).show();
                break;
        }

        if (videoCallFragment != null) {
            this.fullscreenRenderer = videoCallFragment.fullscreenRenderer;
            this.pipRenderer = videoCallFragment.pipRenderer;
        }

        // Create the call object.
        // We add the intent for this activity into the callModel because we need the data from it.
        // We also give it a weak reference so that it can communicate with this activity.
        // I put this after the code above to make sure the VideoCallFragment is instantiated before the callModel is created.
    }

    protected void executeCreateCallModel() {
        callModel = new CallModel(callType, otherUserId, initiator, this);
    }

    public void makeToast(String string) {
        this.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                makeToast2(string);
            }
        });
    }

    public void makeToast2 (String string) {
        Toast.makeText(this, string, Toast.LENGTH_LONG).show();
    }

/*    public boolean onToggleMic() {
        return callModel.toggleMic();
    }*/

    public void onCallHangUp() {
        CallManager.getInstance().remoteHangup();
    }

    public void endCall(String remoteOrLocal) {
        Intent intent = new Intent(CallActivity2.this, ConnectActivity.class);
        intent.putExtra(Keys.HANGUP, remoteOrLocal);
        startActivity(intent);
    }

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
                                callModel.callManager.remoteHangup();
                            }
                        })
                .create()
                .show();
    }

/*    public boolean onToggleMic() {
        return callModel.toggleMic();
    }

    public void onCameraSwitch() {
        callModel.onCameraSwitch();
    }*/

    private void checkPermissions() {
        if(Build.VERSION.SDK_INT >= 23)
        {
            if(ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_DENIED  ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.MODIFY_AUDIO_SETTINGS) == PackageManager.PERMISSION_DENIED  ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_DENIED)
                requestPermissions(new String[]{Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO, Manifest.permission.MODIFY_AUDIO_SETTINGS}, CAMERA_PERMISSION_CODE);
        }
    }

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
    protected void onStart() {
        super.onStart();
    }

    @Override
    protected void onStop() {
        super.onStop();
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

}
