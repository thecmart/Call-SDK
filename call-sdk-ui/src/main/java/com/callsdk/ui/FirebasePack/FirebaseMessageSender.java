package com.callsdk.ui.FirebasePack;

import static com.callsdk.ui.actualUI.VideoCallFragment.TAG;

import android.util.Log;

import com.callsdk.ui.SendNotificationPack.Token;
import com.callsdk.ui.actualCore.Keys;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Map;

import firestream.chat.message.Body;
import firestream.chat.namespace.Fire;
import io.reactivex.functions.Action;
import io.reactivex.functions.Consumer;

public class FirebaseMessageSender {

    // This method sends any kind of message to the firebase account of the other user. The message
    // is in the form of a map which describes the message type and the actual message.
    public void sendMessageToFirebase(String otherUserId, Map<String, Object> data) {
        String signalingType;
        Object signalingTypeObject = data.get("signaling-type");
        if (signalingTypeObject instanceof String) {
            signalingType = (String) signalingTypeObject;
        } else {
            signalingType = Keys.NO_SIGNALING_TYPE;
        }
        Fire.stream().sendMessageWithBody(otherUserId, new Body(data)).subscribe(new Action() {
            @Override
            public void run() throws Exception {

            }
        }, new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {
                handleErrorFromSending(signalingType, throwable);
            }
        });
    }

    // Sometimes there is no error message, so there are two options here. One for when there is and one for when there is not.
    private void handleErrorFromSending (String messageType, Throwable throwable) {
        if (throwable.getMessage() != null) {
            Log.d(TAG, "Failed to send " + messageType + " message to other user. Error: " + throwable.getMessage());
        }
        else {
            Log.d(TAG, "Failed to send " + messageType + " message to other user. No error message given" );
        }
    }

    public void setTokenOnFirebase(Token token) {
        if (FirebaseAuth.getInstance().getCurrentUser().getUid() != null) {
            FirebaseDatabase.getInstance().getReference("Tokens").child(FirebaseAuth.getInstance().getCurrentUser().getUid()).setValue(token);
        }
        else {
            Log.d(TAG, "setTokenOnFirebase: FAILED because Uid is null");
        }
    }

    public void setEmailInFirebase(String email) {
        if (FirebaseAuth.getInstance().getCurrentUser().getUid() != null) {
            FirebaseDatabase.getInstance().getReference("firestream/prod/users").child(FirebaseAuth.getInstance().getCurrentUser().getUid()).child("email").setValue(email);
        }
        else {
            Log.d(TAG, "setEmailOnFirebase: FAILED because Uid is null");
        }
    }

    public void setUidInFirebase(String uid) {
        if (FirebaseAuth.getInstance().getCurrentUser().getUid() != null) {
            FirebaseDatabase.getInstance().getReference("firestream/prod/users").child(FirebaseAuth.getInstance().getCurrentUser().getUid()).child("uid").setValue(uid);
        }
        else {
            Log.d(TAG, "setUidOnFirebase: FAILED because Uid is null");
        }
    }

    public void setUsernameInFirebase(String username) {
        if (FirebaseAuth.getInstance().getCurrentUser().getUid() != null) {
            FirebaseDatabase.getInstance().getReference("firestream/prod/users").child(FirebaseAuth.getInstance().getCurrentUser().getUid()).child("username").setValue(username);
        }
        else {
            Log.d(TAG, "setUidOnFirebase: FAILED because Uid is null");
        }
    }
}
