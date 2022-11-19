package com.callsdk.call_sdk_notifications;

import android.util.Log;

import androidx.annotation.NonNull;

import com.callsdk.core.FirebaseMessagingSenderPack.FirebaseMessageSender;
import com.callsdk.core.actualCore.CallManager;
import com.callsdk.core.actualCore.Config;
import com.callsdk.core.actualCore.Keys;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.messaging.FirebaseMessaging;

public class FirebaseTokenProcessor implements com.callsdk.core.NotificationPack.FirebaseTokenProcessor {

    protected FirebaseMessageSender firebaseMessageSender;

    public FirebaseTokenProcessor() {
        this.firebaseMessageSender = CallManager.getInstance().getFirebaseMessageSenderInterface();
    }

    // This is where the token from firebase that allows for firebase cloud messages to be sent from phone to phone is retrieved.
    public void updateToken() {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(new OnCompleteListener<String>() {
            @Override
            public void onComplete(@NonNull Task<String> task) {
                if (!task.isSuccessful()) {
                    Log.w(Keys.TAG, Config.getContext().getString(com.callsdk.call_sdk_ui.R.string.FCM_fail), task.getException());
                    return;
                }

                // Get new FCM registration token, and write it into the appropriate location in firebase.
                String token = task.getResult();
                firebaseMessageSender.setTokenOnFirebase(token);

                // Log and toast
                String msg = Config.getContext().getString(com.callsdk.call_sdk_ui.R.string.token_colon) + token;
                Log.d(Keys.TAG, msg);
            }
        });
    }
}
