package com.callsdk.ui;

import static com.callsdk.ui.VideoCallFragment.TAG;

import android.util.Log;

import java.util.Map;

import firestream.chat.message.Body;
import firestream.chat.namespace.Fire;
import io.reactivex.functions.Action;
import io.reactivex.functions.Consumer;
import sdk.guru.common.RX;

public class FirebaseMessageSender {

    // These methods are mostly identical but I keep them seaprate because of the different error keys.
    // Maybe I should make one method out of it?

    public void sendOfferSdp(String otherUserId, Map<String, Object> sdp) {
        Fire.stream().sendMessageWithBody(otherUserId, new Body(sdp)).subscribe(new Action() {
            @Override
            public void run() throws Exception {

            }
        }, new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {
                handleErrorFromSending(Keys.OFFER_SDP, throwable);
            }
        });
    }

    public void sendAnswerSdp(String otherUserId, Map<String, Object> sdp) {
        Fire.stream().sendMessageWithBody(otherUserId, new Body(sdp)).subscribe(new Action() {
            @Override
            public void run() throws Exception {

            }
        }, new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {
                handleErrorFromSending(Keys.ANSWER_SDP, throwable);
            }
        });
    }

    public void sendIceCandidates(String otherUserId, Map<String, Object> currentIceCandidate) {
        Fire.stream().sendMessageWithBody(otherUserId, new Body(currentIceCandidate)).subscribe(new Action() {
            @Override
            public void run() throws Exception {

            }
        }, new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {
                handleErrorFromSending(Keys.SEND_ICE_CANDIDATE, throwable);
            }
        });
    }

    public void sendMessageToStartCall(String otherUserId, Map<String, Object> data) {
        Fire.stream().sendMessageWithBody(otherUserId, new Body(data)).observeOn(RX.main()).subscribe(new Action() {
            @Override
            public void run() throws Exception {
            }
        }, new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {
                handleErrorFromSending(Keys.START_CALL, throwable);
            }
        });
    }

    public void notifyOtherUserReady(String otherUserId, Map<String, Object> data) {
        Fire.stream().sendMessageWithBody(otherUserId, new Body(data)).observeOn(RX.main()).subscribe(new Action() {
            @Override
            public void run() throws Exception {
            }
        }, new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {
                handleErrorFromSending(Keys.NOTIFY_OTHER_USER_READY, throwable);
            }
        });
    }

    public void hangup(String otherUserId, Map<String, Object> data) {
        Fire.stream().sendMessageWithBody(otherUserId, new Body(data)).subscribe(new Action() {
            @Override
            public void run() throws Exception {

            }
        }, new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {
                handleErrorFromSending(Keys.HANGUP, throwable);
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
}
