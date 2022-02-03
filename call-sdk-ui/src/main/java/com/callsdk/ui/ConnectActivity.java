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
import android.widget.ImageButton;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import firestream.chat.chat.User;
import firestream.chat.message.Body;
import firestream.chat.message.Message;
import firestream.chat.namespace.Fire;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Action;
import io.reactivex.functions.Consumer;
import sdk.guru.common.Event;
import sdk.guru.common.RX;



public class ConnectActivity extends AppCompatActivity {

    private static final String TAG = "ConnectActivity";
    private Boolean initiator;
    private FirebaseAuth mAuth;
    private TextView textViewId;
    private TextView textViewModel;
    private String otherUser;
    private String myUserId;
    // public Disposable d;
    public Disposable otherUserReadyDisposable;

    //request codes
    private int CAMERA_PERMISSION_CODE = 0;

    // [START auth_fui_create_launcher]
    // See: https://developer.android.com/training/basics/intents/result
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

        EditText editTextId = findViewById(R.id.editTextId);
        textViewId = findViewById(R.id.textViewId);
        textViewModel = findViewById(R.id.model);
        Button setIdButton = findViewById(R.id.button2);
        Button logoutButton = findViewById(R.id.button3);
        Button connectButton2 = findViewById(R.id.connectButton);
        ImageButton connectButton = findViewById(R.id.connect_button);

        mAuth = FirebaseAuth.getInstance();

        String hangup = getIntent().getStringExtra(Keys.HANGUP);
        if (hangup != null) {
            if (hangup.equals(Keys.REMOTE_HANGUP))
                Toast.makeText(this, "Call was ended by other user.", Toast.LENGTH_LONG).show();
            else if (hangup.equals(Keys.LOCAL_HANGUP)) {
                Toast.makeText(this, "You have ended the call.", Toast.LENGTH_LONG).show();
            }
            else {
                return;
            }
        }


/*        d = Fire.stream().getSendableEvents().getMessages().pastAndNewEvents().observeOn(RX.main()).subscribe(messageEvent -> {
            if (messageEvent.isAdded()) {
                Object a = messageEvent.get().getBody().get();
                if (a instanceof HashMap) {
                    Object textObject = ((HashMap<?, ?>) a).get("type");
                    if (textObject instanceof String) {
                        String text = textObject.toString();
                        Toast.makeText(ConnectActivity.this, text, Toast.LENGTH_LONG).show();
                        if (text.equals("startCall") || text.equals(Keys.START_CALL)) {
                            Log.d(TAG, "Start call message received");
                            Object textObject2 = ((HashMap<?, ?>) a).get("myUserId");
                            if (textObject2 instanceof String) {
                                String otherUserId = textObject2.toString();
                                initiator = false;
                                startCallAsReceiver(otherUserId);
                            }
                        }
                        if (text.equals("thisUserReady")) {
                            Log.d(TAG, "Other user ready message received");
                            initiator = true;
                            Intent intent = new Intent(ConnectActivity.this, CallActivity2.class);
                            intent.putExtra(Keys.CALL_TYPE, 1);
                            intent.putExtra(Keys.INITIATOR, initiator);
                            intent.putExtra(Keys.MY_USER_ID, myUserId);
                            intent.putExtra(Keys.OTHER_USER, otherUser);
                            d.dispose();
                            startActivity(intent);
                        }
                    }
                }
            }
        });*/


        // Fire.stream().manage(d);

        textViewModel.setText(Build.MODEL);
        if (Build.MODEL.equals("SM-A405FN")) {
            otherUser = "qsXTzHJuu5duWFlsmvapTpTHJty1";
            myUserId = "QUHk4Xh9NYafSddpbRRhgkR34ve2";
            initiator = true;
        } else if (Build.MODEL.equals("Nokia G10")) {
            otherUser = "QUHk4Xh9NYafSddpbRRhgkR34ve2";
            myUserId = "qsXTzHJuu5duWFlsmvapTpTHJty1";
            initiator = false;
        } else {
            Log.d(TAG, "onCreate: Model was not in list");
        }

        CallManager.getInstance();
        CallManager.setMyUserId(myUserId);
        CallManager.setOtherUserId(otherUser);
        CallManager.getInstance().createRootEglBase();
        CallManager.getInstance().setConnectActivityWeakReferece(this);

        connectButton2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Map<String, Object> data = new HashMap<>();
                data.put("type", "message");
                data.put("alpha", "beta");
                data.put("gamma", "delta");
                data.put("epsilon", "chi");
                data.put("signaling-type", "signaling type");

                Fire.stream().sendMessageWithBody(otherUser, new Body(data)).observeOn(RX.main()).doOnComplete(() -> {
                    Toast.makeText(ConnectActivity.this, "Start call message sent", Toast.LENGTH_LONG).show();
                    Log.d(TAG, "Sent test message to other user in Firebase.");
                }).doOnError(throwable -> {
                    Throwable a = throwable;
                    Toast.makeText(ConnectActivity.this, throwable.getMessage(), Toast.LENGTH_LONG).show();
                    Log.d(TAG, "Failed to send test message to other user in Firebase.");
                }).subscribe(new Action() {
                    @Override
                    public void run() throws Exception {

                    }
                }, new Consumer<Throwable>() {
                    @Override
                    public void accept(Throwable throwable) throws Exception {
                        Throwable a = throwable;
                        if (a.getMessage() != null) {
                            Log.d(TAG, "Failed to send test message to other user in Firebase. Error: " + a.getMessage().toString());
                        }
                        Log.d(TAG, "Failed to send test message to other user in Firebase. Error: NULL" );
                    }
                });
            }
        });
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

        connectButton.setOnClickListener(connectListener);
        checkPermissions();
    }

    public void onOtherUserReadyMessageReceived() {
        Log.d(TAG, "Other user ready message received");
        initiator = true;
        Intent intent = new Intent(ConnectActivity.this, CallActivity2.class);
        intent.putExtra(Keys.CALL_TYPE, 1);
        intent.putExtra(Keys.INITIATOR, initiator);
        intent.putExtra(Keys.MY_USER_ID, myUserId);
        intent.putExtra(Keys.OTHER_USER, otherUser);
        // d.dispose();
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
                        // ...
                    }
                });
        // [END auth_fui_signout]
    }

    public void setMyId (String string) {
        User.currentUser().setId(string);
    }

    public String getMyId () {
        return User.currentUser().getId();
    }

    @Override
    public void onStart() {
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        updateUI(currentUser);

        // signInAnonymously();
    }

    private void updateUI(FirebaseUser user) {
        if (user != null) {
            textViewId.setText(user.getUid());
        }
        else {
            textViewId.setText("No User");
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

    public void startCallAsReceiver(String otherUser) {

        initiator = false;

        Intent intent = new Intent(ConnectActivity.this, CallActivity2.class);
        intent.putExtra(Keys.CALL_TYPE, 1);
        intent.putExtra(Keys.INITIATOR, initiator);
        intent.putExtra(Keys.MY_USER_ID, myUserId);
        intent.putExtra(Keys.OTHER_USER, otherUser);
        // d.dispose();
        Log.d(TAG, "start call as receiver triggered" );
        startActivity(intent);
    }

    private final OnClickListener connectListener = new OnClickListener() {
        @Override
        public void onClick(View view) {
            sendMessageToStartCall();
        }
    };

    private void sendMessageToStartCall() {

        CallManager.getInstance().sendMessageToStartCall();

 /*       Map<String, Object> data = new HashMap<>();
        data.put("type", "message");
        data.put("myUserId", myUserId);
        data.put("signaling-type", Keys.START_CALL);

        Fire.stream().sendMessageWithBody(otherUser, new Body(data)).observeOn(RX.main()).doOnComplete(() -> {
            Toast.makeText(ConnectActivity.this, "Start call message sent", Toast.LENGTH_LONG).show();
            Log.d(TAG, "Sent start call message other user via Firebase.");
        }).doOnError(throwable -> {
            Throwable a = throwable;
            Toast.makeText(ConnectActivity.this, throwable.getMessage(), Toast.LENGTH_LONG).show();
            Log.d(TAG, "Failed to send start call message to other user");
        }).subscribe(new Action() {
            @Override
            public void run() throws Exception {

            }
        }, new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {
                Throwable a = throwable;
                if (a.getMessage() != null) {
                    Log.d(TAG, "Failed to send start call message to other user. Error: " + a.getMessage().toString());
                }
                Log.d(TAG, "Failed to send start call message to other user. Error: NULL" );
            }
        });*/
    }

    private void checkPermissions() {
        if(Build.VERSION.SDK_INT >= 23)
        {
            if(ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_DENIED  ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.MODIFY_AUDIO_SETTINGS) == PackageManager.PERMISSION_DENIED  ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_DENIED)
                requestPermissions(new String[]{Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO, Manifest.permission.MODIFY_AUDIO_SETTINGS}, CAMERA_PERMISSION_CODE);
        }
    }
}