package com.callsdk.SendNotificationPack;

import android.util.Log;

import androidx.annotation.NonNull;

import com.callsdk.FirebaseMessaging.FirebaseMessageSenderInterface;
import com.callsdk.FirebasePack.FirebaseMessagingService;
import com.callsdk.actualCore.CallManager;
import com.callsdk.actualCore.Config;
import com.callsdk.actualCore.Keys;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.messaging.FirebaseMessaging;
import com.webrtc.call_sdk_core.R;

public class MyFirebaseIdService extends FirebaseMessagingService {

    @Override
    public void onNewToken(String s) {

        super.onNewToken(s);
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(new OnCompleteListener<String>() {
            @Override
            public void onComplete(@NonNull Task<String> task) {
                if (!task.isSuccessful()) {
                    Log.w(Keys.TAG, Config.getContext().getString(R.string.fcm_registration_token_fail), task.getException());
                    return;
                }

                // Get new FCM registration token.
                String token = task.getResult();
                Token tokenObject = new Token(token);

                // NEED TO REWRITE THIS AT SOME POINT!!!
                if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                    FirebaseMessageSenderInterface firebaseMessageSenderInterface = CallManager.getInstance().getFirebaseMessageSenderInterface();
                    firebaseMessageSenderInterface.setTokenOnFirebase(tokenObject);

                    // Log and toast
                    String msg = Config.getContext().getString(R.string.token_colon)+ token;
                    Log.d(Keys.TAG, msg);
                }
                else {
                    Log.d(Keys.TAG, Config.getContext().getString(R.string.token_not_updated_registration_is_null));
                }
            }
        });
    }
}
