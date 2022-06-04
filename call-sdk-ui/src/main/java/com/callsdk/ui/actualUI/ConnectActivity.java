package com.callsdk.ui.actualUI;

import android.Manifest;
import android.content.DialogInterface;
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
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.callsdk.ui.FirebasePack.FirebaseMessageSender;
import com.callsdk.ui.FirebasePack.FirebaseUserDataRetrievalInterface;
import com.callsdk.ui.FirebaseQuearyPack.CallUser;
import com.callsdk.ui.FirebaseQuearyPack.FirebaseQuearyClass;
import com.callsdk.ui.FirebaseQuearyPack.UserSearchActivity;
import com.callsdk.ui.SendNotificationPack.APIService;
import com.callsdk.ui.SendNotificationPack.Client;
import com.callsdk.ui.SendNotificationPack.Data;
import com.callsdk.ui.SendNotificationPack.MyResponse;
import com.callsdk.ui.SendNotificationPack.NotificationSender;
import com.callsdk.ui.SendNotificationPack.Token;
import com.callsdk.ui.actualCore.ActivityMessageInterface;
import com.callsdk.ui.actualCore.CallManager;
import com.callsdk.ui.actualCore.Config;
import com.callsdk.ui.actualCore.InternalMessageType;
import com.callsdk.ui.actualCore.Keys;
import com.firebase.ui.auth.AuthUI;
import com.firebase.ui.auth.FirebaseAuthUIActivityResultContract;
import com.firebase.ui.auth.IdpResponse;
import com.firebase.ui.auth.data.model.FirebaseAuthUIAuthenticationResult;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.messaging.FirebaseMessaging;
import com.webrtc.call_sdk_ui.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class ConnectActivity extends AppCompatActivity implements ActivityMessageInterface {

    private static final String TAG = "ConnectActivity";
    private Boolean initiator;
    private FirebaseAuth mAuth;
    private TextView otherUserNameEditText;
    private TextView textViewModel;
    private TextView myUserId;
    private TextView myUserName;
    private String myUserIdString;
    private EditText callUserEditText;
    private Integer callType = 1;
    private EditText title;
    private EditText message;
    private EditText userId;
    private FirebaseUserDataRetrievalInterface firebaseUserDataRetrievalInterface;
    private APIService apiService;
    private boolean usernameExists;
    private Button loginButton;
    private Button logoutButton;
    String usernameDialogBoxText;

    // This is the integer to check for permissions.
    private int CAMERA_PERMISSION_CODE = 0;

    // This is run in order to trigger the sign in process.
    private final ActivityResultLauncher<Intent> signInLauncher = registerForActivityResult(
            new FirebaseAuthUIActivityResultContract(),
            new ActivityResultCallback<FirebaseAuthUIAuthenticationResult>() {
                @Override
                public void onActivityResult(FirebaseAuthUIAuthenticationResult result) {
                    onSignInResult(result);
                }
            }
    );
    // [END auth_fui_create_launcher]

    // At the moment only the email sign in process is active, but the others can be activated if need be.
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
            setAllFirebaseAndUIData();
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

        callUserEditText = findViewById(R.id.user_to_be_called);
        otherUserNameEditText = findViewById(R.id.other_user_name);
        textViewModel = findViewById(R.id.model);
        myUserId = findViewById(R.id.your_user_id);
        myUserName = findViewById(R.id.your_user_name);
        loginButton = findViewById(R.id.loginButton);
        logoutButton = findViewById(R.id.logoutButton);
        Button startVideoCallButton = findViewById(R.id.start_video_call);
        Button startAudioCallButton = findViewById(R.id.start_audio_call);
        title = findViewById(R.id.titleId);
        message = findViewById(R.id.messageId);
        userId = findViewById(R.id.userId);
        Button sendPushNotification = findViewById(R.id.send_push_notification);
        Button search = findViewById(R.id.search);

        loginButton.setVisibility(View.GONE);
        logoutButton.setVisibility(View.GONE);

        apiService = Client.getClient(Keys.GOOGLE_APIS).create(APIService.class);

        // https://fcm.googleapis.com/
        // https://fcm.googleapis.com/fcm/send/
        sendPushNotification.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {
                FirebaseDatabase.getInstance().getReference().child(Keys.TOKENS).child(userId.getText().toString().trim()).child(Keys.TOKEN).addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        String usertoken = dataSnapshot.getValue(String.class);
                        // HERE WE SEND A NOTIFICATION TO THE OTHER PHONE TO START THE CALL
                        // TODO: Change the way the Call Type coding works.
                        sendNotifications(usertoken, otherUserNameEditText.toString(), userId.getText().toString(), "1");
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {

                    }
                });
            }
        });

        search.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {
                Intent i = new Intent(ConnectActivity.this, UserSearchActivity.class);
                startActivity(i);
            }
        });

        mAuth = FirebaseAuth.getInstance();

        String otherUserSelected = getIntent().getStringExtra(Keys.USER_SELECTED);
        if (otherUserSelected != null) {

            String userToBeCalled = CallManager.getInstance().getOtherCallUser().uid;
            String nameToBeCalled = CallManager.getInstance().getOtherCallUser().username;
            callUserEditText.setText(userToBeCalled);
            otherUserNameEditText.setText(nameToBeCalled);
            CallManager.setOtherUserId(userToBeCalled);
            // This is a test to send the push notification.
            userId.setText(userToBeCalled);
        }

        // This code is run if you are in a call and you or the other user hangs up.
        String hangup = getIntent().getStringExtra(Keys.HANGUP);
        if (hangup != null) {

            callUserEditText.setText(CallManager.getInstance().getOtherUserId());
            getUserNameForUID(CallManager.getInstance().getOtherUserId());
            checkIfUserHasUsername();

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

        textViewModel.setText(Build.MODEL);

        // Here the other user's name is extracted from the interface and presented here.
        firebaseUserDataRetrievalInterface = Config.getFirebaseUserDataRetrieval();

        // The CallManager must be instantiated.
        CallManager.getInstance();
        CallManager.getInstance().setCurrentActivity(this);

        // Buttons are set.
        startAudioCallButton.setOnClickListener(connectListenerAudioCall);
        startVideoCallButton.setOnClickListener(connectListenerVideoCall);

        loginButton.setOnClickListener(new View.OnClickListener() {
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

    private void updateToken () {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(new OnCompleteListener<String>() {
            @Override
            public void onComplete(@NonNull Task<String> task) {
                if (!task.isSuccessful()) {
                    Log.w(Keys.TAG, getString(R.string.FCM_fail), task.getException());
                    return;
                }

                // Get new FCM registration token.
                String token = task.getResult();
                Token tokenObject = new Token(token);
                // NEED TO REWRITE THIS AT SOME POINT!!!
                FirebaseMessageSender firebaseMessageSender = new FirebaseMessageSender();
                firebaseMessageSender.setTokenOnFirebase(tokenObject);

                // Log and toast
                String msg = getString(R.string.token_colon) + token;
                Log.d(Keys.TAG, msg);
            }
        });
    }

    public void getUserNameForUID (String userUid) {
        FirebaseDatabase.getInstance().getReference().child(Keys.FIRESTREAM_PROD_USERS).child(userUid).child(Keys.USERNAME).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                String userName = dataSnapshot.getValue(String.class);
                setOtherUserName(userName);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                setOtherUserName(null);
            }
        });
    }

    public void setOtherUserName(@Nullable String userName) {
        otherUserNameEditText.setText(userName);
    }

    public void sendNotifications(String usertoken, String userName, String userUid, String callType) {
        Data data = new Data(userName, userUid, callType);
        NotificationSender sender = new NotificationSender(data, usertoken);
        apiService.sendNotifcation(sender).enqueue(new Callback<MyResponse>() {
            @Override
            public void onResponse(Call<MyResponse> call, Response<MyResponse> response) {
                if (response.code() == 200) {
                    if (response.body().success != 1) {
                        Toast.makeText(ConnectActivity.this, getString(R.string.failed_colon), Toast.LENGTH_LONG);
                    }
                }
            }

            @Override
            public void onFailure(Call<MyResponse> call, Throwable t) {
                String string = t.toString();
            }
        });
    }

    // The otherUserId is derived from the actual edit text, so that you can manually enter who you
    // would like to call if you know their ID.
    private final OnClickListener connectListenerVideoCall = new OnClickListener() {
        @Override
        public void onClick(View view) {

            if (!callUserEditText.getText().toString().isEmpty()) {
                callType = 1;

                CallManager.setOtherUserId(callUserEditText.getText().toString());
                CallManager.getInstance().sendMessageToStartCall(callType);

                initiator = true;

                Intent intent = new Intent(ConnectActivity.this, RingingActivity.class);
                // Call Type 1 means it is a video call, 2 would mean an audio call.
                intent.putExtra(Keys.CALL_TYPE, callType);
                intent.putExtra(Keys.INITIATOR, initiator);
                intent.putExtra(Keys.MY_USER_ID, myUserIdString);
                intent.putExtra(Keys.OTHER_USER, callUserEditText.getText().toString());
                Log.d(TAG, getString(R.string.start_call_receiver));
                startActivity(intent);
            } else {
                showToast(getString(R.string.must_select_user_to_call));
            }
        }
    };

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private final OnClickListener connectListenerAudioCall = new OnClickListener() {
        @Override
        public void onClick(View view) {

            if (!callUserEditText.getText().toString().isEmpty()) {
                callType = 2;

                CallManager.setOtherUserId(callUserEditText.getText().toString());
                CallManager.getInstance().sendMessageToStartCall(callType);

                initiator = true;

                Intent intent = new Intent(ConnectActivity.this, RingingActivity.class);
                // Call Type 1 means it is a video call, 2 would mean an audio call.
                intent.putExtra(Keys.CALL_TYPE, callType);
                intent.putExtra(Keys.INITIATOR, initiator);
                intent.putExtra(Keys.MY_USER_ID, myUserIdString);
                intent.putExtra(Keys.OTHER_USER, callUserEditText.getText().toString());
                Log.d(TAG, getString(R.string.start_call_receiver));
                startActivity(intent);
            } else {
                showToast(getString(R.string.must_select_user_to_call));
            }
        }
    };

    public void signOut() {
        // [START auth_fui_signout]
        AuthUI.getInstance()
                .signOut(this)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            updateUI(null, null);
                        }
                        // Do whatever else needs to be done on completion here.
                    }
                });
        // [END auth_fui_signout]
    }

    @Override
    public void onStart() {
        super.onStart();
        // signInAnonymously();
        setAllFirebaseAndUIData();
    }

    public void setAllFirebaseAndUIData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            updateToken();
            writeEmailToFirebase(currentUser);
            writeUidToFirebase(currentUser);
            checkIfUserHasUsername();
            getThisUserCallUserObject();
        }
    }

    public void getThisUserCallUserObject() {
        String thisUserUid = mAuth.getUid();
        FirebaseDatabase.getInstance().getReference().child(Keys.FIRESTREAM_PROD_USERS).child(thisUserUid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                CallUser callUser = dataSnapshot.getValue(CallUser.class);
                CallManager.getInstance().setMyCallUserObject(callUser);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.d(TAG, getString(R.string.call_user_is_null));
            }
        });
    }
    
    // This is triggered when the user has logged in.
    private void updateUI(@Nullable FirebaseUser user, @Nullable String username) {
        if (user != null) {
            myUserIdString = user.getUid();
            myUserId.setText(myUserIdString);
            myUserName.setText(username);
            toggleLoginButtons(true);
        } else {
            myUserIdString = null;
            myUserId.setText("");
            myUserName.setText("");
            toggleLoginButtons(false);
        }
    }

    private void toggleLoginButtons(Boolean loggedIn) {
        if (loggedIn) {
           loginButton.setVisibility(View.GONE);
           logoutButton.setVisibility(View.VISIBLE);
        } else {
            loginButton.setVisibility(View.VISIBLE);
            logoutButton.setVisibility(View.GONE);
        }
    }

    private void checkIfUserHasUsername() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        String email = currentUser.getEmail();
        Query query = FirebaseQuearyClass.getInstance().getListOfUsers(email);
        query.addListenerForSingleValueEvent(valueEventListener);
    }

    ValueEventListener valueEventListener = new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot snapshot) {
            List<CallUser> callUsers = new ArrayList<>();
            if (snapshot.exists()) {
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    CallUser callUser = dataSnapshot.getValue(CallUser.class);
                    callUsers.add(callUser);
                }
                if (callUsers.size() > 1) {
                    Log.e(TAG, getString(R.string.error_multiple_users));
                    return;
                }
                if (callUsers.size() == 0) {
                    Log.e(TAG, getString(R.string.no_email_found));
                    return;
                }
                CallUser callUser = callUsers.get(0);
                if (callUser.username == null) {
                    makeUserGetAUsername();
                } else {
                    updateUI(FirebaseAuth.getInstance().getCurrentUser(), callUser.username);
                }
            }
        }

        @Override
        public void onCancelled(@NonNull DatabaseError error) {

        }
    };

    private void makeUserGetAUsername() {
        usernameDialogBoxText = getString(R.string.need_username_body);
        final EditText usernameEditText = new EditText(this);
        new AlertDialog.Builder(this)
                .setTitle(getText(R.string.need_username_title))
                .setMessage(usernameDialogBoxText)
                .setView(usernameEditText)
                .setCancelable(false)
                .setNeutralButton(R.string.ok,
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int id) {
                                if (!checkIfUsernameAlreadyExists(usernameEditText.getText().toString())) {
                                    writeUsernameToFirebase(mAuth.getCurrentUser(), usernameEditText.getText().toString());
                                    updateUI(FirebaseAuth.getInstance().getCurrentUser(), usernameEditText.getText().toString());
                                    dialog.cancel();
                                } else {
                                    usernameEditText.setText(R.string.username_taken);
                                    usernameDialogBoxText = getString(R.string.username_taken);
                                }
                            }
                        })
                .create()
                .show();
    }

    private boolean checkIfUsernameAlreadyExists(String potentialUsername) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        Query query = FirebaseQuearyClass.getInstance().getListOfUserNames(potentialUsername);
        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<CallUser> callUsers = new ArrayList<>();
                if (snapshot.exists()) {
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        CallUser callUser = dataSnapshot.getValue(CallUser.class);
                        callUsers.add(callUser);
                    }
                    if (callUsers.size() >= 1) {
                        usernameExists = true;
                    } else {
                        usernameExists = false;
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
        return usernameExists;
    }

    private void writeEmailToFirebase(FirebaseUser user) {
        if (user != null) {
            if(user.getEmail() != null) {
                FirebaseMessageSender firebaseMessageSender = new FirebaseMessageSender();
                firebaseMessageSender.setEmailInFirebase(user.getEmail());
            } else {
                Toast.makeText(this, getString(R.string.email_is_null), Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(this, getString(R.string.user_is_null), Toast.LENGTH_LONG).show();
        }
    }

    private void writeUidToFirebase(FirebaseUser user) {
        if (user != null) {
            if(user.getUid() != null) {
                FirebaseMessageSender firebaseMessageSender = new FirebaseMessageSender();
                firebaseMessageSender.setUidInFirebase(user.getUid());
            } else {
                Toast.makeText(this, getString(R.string.email_is_null), Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(this, getString(R.string.user_is_null), Toast.LENGTH_LONG).show();
        }
    }

    private void writeUsernameToFirebase(FirebaseUser user, String userName) {
        if (user != null) {
            if(user.getUid() != null) {
                FirebaseMessageSender firebaseMessageSender = new FirebaseMessageSender();
                firebaseMessageSender.setUsernameInFirebase(userName);
            } else {
                Toast.makeText(this, getString(R.string.email_is_null), Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(this, getString(R.string.user_is_null), Toast.LENGTH_LONG).show();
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
                            Log.d(TAG, getString(R.string.signin_anonymously_success));
                            FirebaseUser user = mAuth.getCurrentUser();
                            // updateUI(user);
                        } else {
                            // If sign in fails, display a message to the user.
                            Log.w(TAG, getString(R.string.signin_anonymously_failure), task.getException());
                            Toast.makeText(ConnectActivity.this, getString(R.string.authentication_failed),
                                    Toast.LENGTH_SHORT).show();
                            // updateUI(null);
                        }
                    }
                });
        // [END signin_anonymously]
    }

    // These permissions are needed for the app to run. Should I tell the user that the app cannot function
    // If these are not granted? This doesn't always work as well. Once the options have been made,
    // you have to then manually change them in the app settings. Otherwise they are stuck forever.
    // I am still not sure how to fix this permanently.
    private void checkPermissions() {
        // Before version 23, the permissions were asked of the user when the app was first launched.
        if(Build.VERSION.SDK_INT >= 23)
        {
            if(ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_DENIED  ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.MODIFY_AUDIO_SETTINGS) == PackageManager.PERMISSION_DENIED  ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_DENIED) {
                new AlertDialog.Builder(this)
                        .setTitle(getText(R.string.need_permissions_title))
                        .setMessage(R.string.need_permissions_body)
                        .setCancelable(false)
                        .setNeutralButton(R.string.ok,
                                new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int id) {
                                        dialog.cancel();
                                        requestPermissions(new String[]{Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO, Manifest.permission.MODIFY_AUDIO_SETTINGS}, CAMERA_PERMISSION_CODE);
                                    }
                                })
                        .create()
                        .show();
            }
        }
    }

    // This is what happens when the permissions have been granted or denied and the system checks to see what they are now. The app cannot function without them.
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if(requestCode == CAMERA_PERMISSION_CODE) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_DENIED ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_DENIED ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.MODIFY_AUDIO_SETTINGS) == PackageManager.PERMISSION_DENIED) {
                new AlertDialog.Builder(this)
                        .setTitle(getText(R.string.permissions_not_granted))
                        .setMessage(R.string.permissions_not_granted_text)
                        .setCancelable(false)
                        .setNeutralButton(R.string.ok,
                                new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int id) {
                                        dialog.cancel();
                                        finish();
                                    }
                                })
                        .create()
                        .show();
            }
        }
    }

    // Here the messages from the CallManager are processed. The only message type relevant here is the message to start a call.
    // This is the case whether this user or the other user initiates the call.
    @Override
    public void messageFromCallManager(Enum<InternalMessageType> internalMessageTypeEnum, Map<String, Object> map) {
        if (internalMessageTypeEnum == InternalMessageType.Start_Call) {
            String otherUser = (String) map.get(Keys.OTHER_USER);
            Integer callType = (Integer) map.get(Keys.CALL_TYPE);
            Intent intent = new Intent(ConnectActivity.this, RingingActivity.class);
            initiator = false;
            intent.putExtra(Keys.CALL_TYPE, callType);
            intent.putExtra(Keys.INITIATOR, initiator);
            intent.putExtra(Keys.MY_USER_ID, myUserIdString);
            intent.putExtra(Keys.OTHER_USER, otherUser);
            Log.d(TAG, getString(R.string.offer_received) );
            startActivity(intent);
        }
    }
}