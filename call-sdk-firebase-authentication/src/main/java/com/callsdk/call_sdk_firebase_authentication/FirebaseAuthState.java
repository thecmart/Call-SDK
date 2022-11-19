package com.callsdk.call_sdk_firebase_authentication;

import androidx.annotation.NonNull;

import com.callsdk.core.FirebaseAuthenticationPack.FirebaseAuthentication;
import com.callsdk.core.actualCore.CallManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class FirebaseAuthState implements FirebaseAuthentication {
    @Override
    public void setFirebaseAuthStateListener() {
        FirebaseAuth.getInstance().addAuthStateListener(new FirebaseAuth.AuthStateListener() {
            @Override
            public void onAuthStateChanged(@NonNull FirebaseAuth firebaseAuth) {
                FirebaseUser currentUser = firebaseAuth.getCurrentUser();
                CallManager.getInstance().onAuthStateChanged(currentUser);
            }
        });
    }
}
