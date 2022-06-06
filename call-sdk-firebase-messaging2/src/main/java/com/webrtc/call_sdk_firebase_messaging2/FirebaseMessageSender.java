package com.webrtc.call_sdk_firebase_messaging2;

import android.util.Log;

import com.callsdk.ui.FirebaseMessaging.FirebaseMessageSenderInterface;
import com.callsdk.ui.SendNotificationPack.Token;
import com.callsdk.ui.actualCore.Config;
import com.callsdk.ui.actualCore.Keys;
import com.callsdk.ui.actualUI.VideoCallFragment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.webrtc.call_sdk_ui.R;

import java.util.Map;

import firestream.chat.message.Body;
import firestream.chat.namespace.Fire;
import io.reactivex.functions.Action;
import io.reactivex.functions.Consumer;

public class FirebaseMessageSender implements FirebaseMessageSenderInterface {

    // This method sends any kind of message to the firebase account of the other user. The message
    // is in the form of a map which describes the message type and the actual message.
    public void sendMessageToFirebase(String otherUserId, Map<String, Object> data) {
        String signalingType;
        Object signalingTypeObject = data.get(Keys.SIGNALING_TYPE);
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
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.failed_to_send) + messageType + Config.getContext().getString(R.string.message_to_other_user) + throwable.getMessage());
        }
        else {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.failed_to_send) + messageType + Config.getContext().getString(R.string.no_error_message));
        }
    }

    public void setTokenOnFirebase(Token token) {
        if (FirebaseAuth.getInstance().getCurrentUser().getUid() != null) {
            FirebaseDatabase.getInstance().getReference(Keys.TOKENS).child(FirebaseAuth.getInstance().getCurrentUser().getUid()).setValue(token);
        }
        else {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.failed_uid_is_null));
        }
    }

    public void setEmailInFirebase(String email) {
        if (FirebaseAuth.getInstance().getCurrentUser().getUid() != null) {
            FirebaseDatabase.getInstance().getReference(Config.getContext().getString(R.string.firestream_prod_users)).child(FirebaseAuth.getInstance().getCurrentUser().getUid()).child(Keys.EMAIL).setValue(email);
        }
        else {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.failed_uid_is_null));
        }
    }

    public void setUidInFirebase(String uid) {
        if (FirebaseAuth.getInstance().getCurrentUser().getUid() != null) {
            FirebaseDatabase.getInstance().getReference(Keys.FIRESTREAM_PROD_USERS).child(FirebaseAuth.getInstance().getCurrentUser().getUid()).child(Keys.UID).setValue(uid);
        }
        else {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.failed_uid_is_null));
        }
    }

    public void setUsernameInFirebase(String username) {
        if (FirebaseAuth.getInstance().getCurrentUser().getUid() != null) {
            FirebaseDatabase.getInstance().getReference(Keys.FIRESTREAM_PROD_USERS).child(FirebaseAuth.getInstance().getCurrentUser().getUid()).child(Keys.USERNAME).setValue(username);
        }
        else {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.failed_uid_is_null));
        }
    }
}
