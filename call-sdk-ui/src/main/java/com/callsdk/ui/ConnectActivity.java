package com.callsdk.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.firebase.ui.auth.AuthUI;
import com.firebase.ui.auth.FirebaseAuthUIActivityResultContract;
import com.firebase.ui.auth.IdpResponse;
import com.firebase.ui.auth.data.model.FirebaseAuthUIAuthenticationResult;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.webrtc.call_sdk_ui.R;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import firestream.chat.message.Message;
import sdk.guru.common.Event;



public class ConnectActivity extends AppCompatActivity implements ActivityMessageInterface {

    private static final String TAG = "ConnectActivity";
    private Boolean initiator;
    private FirebaseAuth mAuth;
    private TextView textViewId2;
    private TextView textViewModel;
    private String otherUser;
    private String myUserId;
    private EditText callUserEditText;
    private Integer callType = 1;

    //request codes
    private int CAMERA_PERMISSION_CODE = 0;

    private final ActivityResultLauncher<Intent> signInLauncher = registerForActivityResult(
            new FirebaseAuthUIActivityResultContract(),
            new ActivityResultCallback<FirebaseAuthUIAuthenticationResult>() {
                @Override
                public void onActivityResult(FirebaseAuthUIAuthenticationResult result) {
                    onSignInResult(result);
                }
            }
    );

    private static void accept(Event<Message> messageEvent) {

    }
    // [END auth_fui_create_launcher]

    public void createSignInIntent() {
        // [START auth_fui_create_intent]
        // Choose authentication providers
        List<AuthUI.IdpConfig> providers = Arrays.asList(
                new AuthUI.IdpConfig.EmailBuilder().build());/*,
                new AuthUI.IdpConfig.PhoneBuilder().build(),
                new AuthUI.IdpConfig.GoogleBuilder().build(),
                new AuthUI.IdpConfig.FacebookBuilder().build(),
                new AuthUI.IdpConfig.TwitterBuilder().build())*/

        // Create and launch sign-in intent
        Intent signInIntent = AuthUI.getInstance()
                .createSignInIntentBuilder()
                .setAvailableProviders(providers)
                .build();
        signInLauncher.launch(signInIntent);
        // [END auth_fui_create_intent]
    }

    // [START auth_fui_result]
    private void onSignInResult(FirebaseAuthUIAuthenticationResult result) {
        IdpResponse response = result.getIdpResponse();
        if (result.getResultCode() == RESULT_OK) {
            // Successfully signed in
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            updateUI(user);
            // ...
        } else {
            // Sign in failed. If response is null the user canceled the
            // sign-in flow using the back button. Otherwise check
            // response.getError().getErrorCode() and handle the error.
            // ...
        }
    }
    // [END auth_fui_result]

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_connect);

        EditText callUserEditText = findViewById(R.id.room_edittext);
        textViewId2 = findViewById(R.id.this_user_text_view);
        textViewModel = findViewById(R.id.model);
        Button setIdButton = findViewById(R.id.loginButton);
        Button logoutButton = findViewById(R.id.logoutButton);
        Button startVideoCallButton = findViewById(R.id.start_video_call);
        Button startAudioCallButton = findViewById(R.id.start_audio_call);

        this.callUserEditText = callUserEditText;

        mAuth = FirebaseAuth.getInstance();

        // This code is run if you are in a call and you or the other user hangs up.
        String hangup = getIntent().getStringExtra(Keys.HANGUP);
        if (hangup != null) {
            if (hangup.equals(Keys.REMOTE_HANGUP))
                Toast.makeText(this, getString(R.string.call_remotely_ended), Toast.LENGTH_LONG).show();
            else if (hangup.equals(Keys.LOCAL_HANGUP)) {
                Toast.makeText(this, getString(R.string.call_locally_ended), Toast.LENGTH_LONG).show();
            }
            else if (hangup.equals(Keys.CALL_DECLINED_REMOTELY)) {
                Toast.makeText(this, getString(R.string.call_remotely_declined), Toast.LENGTH_LONG).show();
            }
            else if (hangup.equals(Keys.CALL_DECLINED_LOCALLY)) {
                Toast.makeText(this, getString(R.string.call_locally_declined), Toast.LENGTH_LONG).show();
            }
            else if (hangup.equals(Keys.CALL_CANCELLED_REMOTELY)) {
                Toast.makeText(this, getText(R.string.call_cancelled_by_other_user), Toast.LENGTH_LONG).show();
            }
            else if (hangup.equals(Keys.CALL_CANCELLED_LOCALLY)) {
                Toast.makeText(this, getText(R.string.call_cancelled_by_you), Toast.LENGTH_LONG).show();
            }
            else if (hangup.equals(Keys.CALL_TIMEOUT)) {
                Toast.makeText(this, getText(R.string.call_timed_out), Toast.LENGTH_LONG).show();
            }
            else if (hangup.equals(Keys.DISCONNECT_WITH_REMOTE_ERROR)) {
                Toast.makeText(this,getText(R.string.call_ended_by_other_user_because_of_error), Toast.LENGTH_LONG).show();
            }
            else if (hangup.equals(Keys.DISCONNECT_WITH_LOCAL_ERROR)) {
                Toast.makeText(this,getText(R.string.call_ended_because_of_error), Toast.LENGTH_LONG).show();
            }
            else {
                return;
            }
        }

        // Determine what your user ID is based on what phone you have. These are hardcoded for now.
        // I need to set up the account login system to re-work this.

        textViewModel.setText(Build.MODEL);
        if (Build.MODEL.equals("SM-A405FN")) {
            otherUser = "qsXTzHJuu5duWFlsmvapTpTHJty1";
            // myUserId = "QUHk4Xh9NYafSddpbRRhgkR34ve2";
            // initiator = true;
        } else if (Build.MODEL.equals("Nokia G10")) {
            otherUser = "QUHk4Xh9NYafSddpbRRhgkR34ve2";
            // myUserId = "qsXTzHJuu5duWFlsmvapTpTHJty1";
            // initiator = false;
        } else {
            Log.d(TAG, "onCreate: Model was not in list");
        }

        callUserEditText.setText(otherUser);

        CallManager.getInstance();
        CallManager.setOtherUserId(otherUser);
        // CallManager.getInstance().setConnectActivityWeakReferece(this);
        CallManager.getInstance().setCurrentActivity(this);

        // I need to pick one of these.
        // Is there any advantage to using a new View.OnclickListener() or doing it this way?
        startAudioCallButton.setOnClickListener(connectListenerAudioCall);
        startVideoCallButton.setOnClickListener(connectListenerVideoCall);

        setIdButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createSignInIntent();
            }
        });
        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                signOut();
            }
        });

        checkPermissions();
    }

    // The otherUserId is derived from the actual edit text, so that you can manually enter who you
    // would like to call if you know their ID.
    private final OnClickListener connectListenerVideoCall = new OnClickListener() {
        @Override
        public void onClick(View view) {
            callType = 1;

            CallManager.setOtherUserId(callUserEditText.getText().toString());
            CallManager.getInstance().sendMessageToStartCall(callType);

            initiator = true;

            Intent intent = new Intent(ConnectActivity.this, RingingActivity.class);
            // Call Type 1 means it is a video call, 2 would mean an audio call. I hardcoded this as a 1 just to make the call work for now.
            intent.putExtra(Keys.CALL_TYPE, callType);
            intent.putExtra(Keys.INITIATOR, initiator);
            intent.putExtra(Keys.MY_USER_ID, myUserId);
            intent.putExtra(Keys.OTHER_USER, otherUser);
            Log.d(TAG, "start call as receiver triggered" );
            startActivity(intent);
        }
    };

    private final OnClickListener connectListenerAudioCall = new OnClickListener() {
        @Override
        public void onClick(View view) {
            callType = 2;
            CallManager.setOtherUserId(callUserEditText.getText().toString());
            CallManager.getInstance().sendMessageToStartCall(callType);

            initiator = true;

            Intent intent = new Intent(ConnectActivity.this, RingingActivity.class);
            // Call Type 1 means it is a video call, 2 would mean an audio call. I hardcoded this as a 1 just to make the call work for now.
            intent.putExtra(Keys.CALL_TYPE, callType);
            intent.putExtra(Keys.INITIATOR, initiator);
            intent.putExtra(Keys.MY_USER_ID, myUserId);
            intent.putExtra(Keys.OTHER_USER, otherUser);
            Log.d(TAG, "start call as receiver triggered" );
            startActivity(intent);
        }
    };

    // When the other user is ready, their CallManager sends a message to start the call here.
    public void onOtherUserReadyMessageReceived() {
        Log.d(TAG, "Other user ready message received");
        initiator = true;
        Intent intent = new Intent(ConnectActivity.this, CallActivity.class);
        intent.putExtra(Keys.CALL_TYPE, callType);
        intent.putExtra(Keys.INITIATOR, initiator);
        intent.putExtra(Keys.MY_USER_ID, myUserId);
        intent.putExtra(Keys.OTHER_USER, otherUser);
        startActivity(intent);
    }

    public void signOut() {
        // [START auth_fui_signout]
        AuthUI.getInstance()
                .signOut(this)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            updateUI(null);
                        }
                        // Do whatever else needs to be done on completion here.
                    }
                });
        // [END auth_fui_signout]
    }

    @Override
    public void onStart() {
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        updateUI(currentUser);
        // signInAnonymously();
    }

    // This is triggered when the user has logged in.
    private void updateUI(FirebaseUser user) {
        if (user != null) {
            textViewId2.setText(user.getUid());
            myUserId = user.getUid();
        }
        else {
            textViewId2.setText("No User");
            Toast.makeText(this, "Warning, your user ID is null!", Toast.LENGTH_LONG).show();
        }
    }

    private void signInAnonymously() {
        // [START signin_anonymously]
        mAuth.signInAnonymously()
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            // Sign in success, update UI with the signed-in user's information
                            Log.d(TAG, "signInAnonymously:success");
                            FirebaseUser user = mAuth.getCurrentUser();
                            updateUI(user);
                        } else {
                            // If sign in fails, display a message to the user.
                            Log.w(TAG, "signInAnonymously:failure", task.getException());
                            Toast.makeText(ConnectActivity.this, "Authentication failed.",
                                    Toast.LENGTH_SHORT).show();
                            updateUI(null);
                        }
                    }
                });
        // [END signin_anonymously]
    }

    // When the other user initiates the call, this is triggered.
    public void startCallAsReceiver(String otherUser, Integer callType) {

        initiator = false;
        Intent intent = new Intent(ConnectActivity.this, CallActivity.class);
        // Call Type 1 means it is a video call, 2 would mean an audio call. I hardcoded this as a 1 just to make the call work for now.
        intent.putExtra(Keys.CALL_TYPE, callType);
        intent.putExtra(Keys.INITIATOR, initiator);
        intent.putExtra(Keys.MY_USER_ID, myUserId);
        intent.putExtra(Keys.OTHER_USER, otherUser);
        Log.d(TAG, "start call as receiver triggered" );
        startActivity(intent);
    }

    // These permissions are needed for the app to run. Should I tell the user that the app cannot function
    // If these are not granted? What about the record function?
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
    public void messageFromCallManager(Enum<InternalMessageType> internalMessageTypeEnum, Map<String, Object> map) {
        if (internalMessageTypeEnum == InternalMessageType.Start_Call) {
            String otherUser = (String) map.get(Keys.OTHER_USER);
            Integer callType = (Integer) map.get(Keys.CALL_TYPE);
            Intent intent = new Intent(ConnectActivity.this, RingingActivity.class);
            initiator = false;
            intent.putExtra(Keys.CALL_TYPE, callType);
            intent.putExtra(Keys.INITIATOR, initiator);
            intent.putExtra(Keys.MY_USER_ID, myUserId);
            intent.putExtra(Keys.OTHER_USER, otherUser);
            Log.d(TAG, "offer to start call message received. Switching to RingingActivity" );
            startActivity(intent);
        }
    }
}