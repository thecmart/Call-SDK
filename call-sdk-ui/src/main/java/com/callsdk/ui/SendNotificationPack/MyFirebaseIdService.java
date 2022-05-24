package com.callsdk.ui.SendNotificationPack;

import android.util.Log;

import androidx.annotation.NonNull;

import com.callsdk.ui.FirebasePack.FirebaseMessageSender;
import com.callsdk.ui.FirebasePack.FirebaseMessagingService;
import com.callsdk.ui.actualCore.Keys;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.messaging.FirebaseMessaging;

public class MyFirebaseIdService extends FirebaseMessagingService {

    @Override
    public void onNewToken(String s) {

        super.onNewToken(s);
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(new OnCompleteListener<String>() {
            @Override
            public void onComplete(@NonNull Task<String> task) {
                if (!task.isSuccessful()) {
                    Log.w(Keys.TAG, "Fetching FCM registration token failed", task.getException());
                    return;
                }

                // Get new FCM registration token.
                String token = task.getResult();
                Token tokenObject = new Token(token);

                // NEED TO REWRITE THIS AT SOME POINT!!!
                if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                    FirebaseMessageSender firebaseMessageSender = new FirebaseMessageSender();
                    firebaseMessageSender.setTokenOnFirebase(tokenObject);

                    // Log and toast
                    String msg = "TOKEN: " + token;
                    Log.d(Keys.TAG, msg);
                }
                else {
                    Log.d(Keys.TAG, "Token not updated on firebase because user is null");
                }
            }
        });
    }
}
