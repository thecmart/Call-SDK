package com.callsdk.ui;

import static com.callsdk.ui.VideoCallFragment.TAG;

import android.util.Log;

import org.webrtc.SessionDescription;

import java.util.HashMap;
import java.util.Map;

import firestream.chat.message.Body;
import firestream.chat.namespace.Fire;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Action;
import io.reactivex.functions.Consumer;
import sdk.guru.common.RX;

public class FirebaseSignaling {

    public Disposable d1;
    public SignalingInterface signalingInterface;
    public String otherUserId;

    public FirebaseSignaling(SignalingInterface signalingInterface) {
        this.signalingInterface = signalingInterface;

        d1 = Fire.stream().getSendableEvents().getMessages().pastAndNewEvents().observeOn(RX.main()).subscribe(messageEvent -> {
            if (messageEvent.isAdded()) {
                Object message = messageEvent.get().getBody().get();
                if (message instanceof HashMap) {
                    Object textObject = ((HashMap<String, Object>) message).get("signaling-type");
                    if (textObject instanceof String) {
                        String signalingType = textObject.toString();
                        Log.d(TAG, signalingType);
                        onMessageReceived((HashMap) message, signalingType);
                    }
                    else {
                        Log.d(TAG, "no signaling-type present in message");
                    }
                }
            }
        });

        Fire.stream().manage(d1);
    }

    public void setOtherUserId(String otherUserId) {
        this.otherUserId = otherUserId;
    }

    private void onMessageReceived(HashMap message, String signalingType) {

        if (signalingType.equals("ice")) {
            Log.d(TAG, "Ice candidate added");
            HashMap<String, Object> currentIceCandidate = (HashMap<String, Object>) message.get("ice");
            signalingInterface.iceCandidatesReceived(currentIceCandidate);
        }
        else if (signalingType.equals("hangup")) {
            Log.d(TAG, "Remote hangup triggered");
            signalingInterface.remoteHangup();
        }
        else if (signalingType.equals("offerSdp")) {
            String sdp = (String) (message.get("desc"));
            signalingInterface.offerReceived(sdp);
        }
        else if (signalingType.equals("answerSdp")) {
            String sdp = (String) (message.get("desc"));
            signalingInterface.answerReceived(sdp);
        }
        else {
            Log.d(TAG, "Unknown signaling type: " + signalingType );
        }
    }

    public void sendIceCandidates(Map<String, Object> ice) {

        Map<String, Object> currentIceCandidate = new HashMap<>();
        currentIceCandidate.put("signaling-type", "ice");
        currentIceCandidate.put("ice", ice);
        currentIceCandidate.put("type", "message");
        Fire.stream().sendMessageWithBody(otherUserId, new Body(currentIceCandidate)).observeOn(RX.main()).doOnComplete(() -> {
            Log.d(TAG, "Send ice candidates message sent");
        }).doOnError(throwable -> {
            String throawbleMessage = throwable.getMessage();
            Log.d(TAG, "Failed to send ice candidates: " + throawbleMessage);
        }).subscribe(new Action() {
            @Override
            public void run() throws Exception {

            }
        }, new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {
                Throwable a = throwable;
                if (a.getMessage() != null) {
                    sendErrorMessage(a.getMessage());
                }
            }
        });
    }

    public void notifyOtherUserReady() {

        Map<String, Object> data = new HashMap<>();
        data.put("signaling-type", "call");
        data.put("call", Fire.stream().currentUserId());
        data.put("type", "thisUserReady");

        Fire.stream().sendMessageWithBody(otherUserId, new Body(data)).observeOn(RX.main()).doOnComplete(() -> {
            Log.d(TAG, "Send call command to other user message sent");
        }).doOnError(throwable -> {
            String throawbleMessage = throwable.getMessage();
            Log.d(TAG, "Failed to send call command to other user: " + throawbleMessage);
        }).subscribe(new Action() {
            @Override
            public void run() throws Exception {

            }
        }, new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {
                Throwable a = throwable;
                if (a.getMessage() != null) {
                    sendErrorMessage(a.getMessage());
                }
            }
        });
    }

    public void sendOfferSdp(SessionDescription sessionDescription) {

        Map<String, Object> sdp = new HashMap<>();
        sdp.put("signaling-type", "offerSdp");
        sdp.put("desc", sessionDescription.description);
        sdp.put("type", "message");

        Fire.stream().sendMessageWithBody(otherUserId, new Body(sdp)).observeOn(RX.main()).doOnComplete(() -> {
            Log.d(TAG, "Sent offer");
        }).doOnError(throwable -> {
            String throawbleMessage = throwable.getMessage();
            Log.d(TAG, "Failed to send offer: " + throawbleMessage);
        }).subscribe(new Action() {
            @Override
            public void run() throws Exception {

            }
        }, new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {
                Throwable a = throwable;
                if (a.getMessage() != null) {
                    sendErrorMessage(a.getMessage());
                }
            }
        });
    }

    public void sendAnswerSdp(SessionDescription sessionDescription) {

        Map<String, Object> sdp = new HashMap<>();
        sdp.put("signaling-type", "answerSdp");
        sdp.put("desc", sessionDescription.description);
        sdp.put("type", "message");

        Fire.stream().sendMessageWithBody(otherUserId, new Body(sdp)).observeOn(RX.main()).doOnComplete(() -> {
            Log.d(TAG, "Sent answer");
        }).doOnError(throwable -> {
            String throawbleMessage = throwable.getMessage();
            Log.d(TAG, "Failed to send offer: " + throawbleMessage);
        }).subscribe(new Action() {
            @Override
            public void run() throws Exception {

            }
        }, new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {
                Throwable a = throwable;
                if (a.getMessage() != null) {
                    sendErrorMessage(a.getMessage());
                }
            }
        });
    }

    public void hangup() {

        Map<String, Object> data = new HashMap<>();
        data.put("signaling-type", "call");
        data.put("call", null);
        data.put("type", "message");

        Fire.stream().sendMessageWithBody(otherUserId, new Body(data)).observeOn(RX.main()).doOnComplete(() -> {
            Log.d(TAG, "Set hangup");
        }).doOnError(throwable -> {
            String throawbleMessage = throwable.getMessage();
            Log.d(TAG, "Failed to set hangup: " + throawbleMessage);
        }).subscribe(new Action() {
            @Override
            public void run() throws Exception {

            }
        }, new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {
                Throwable a = throwable;
                if (a.getMessage() != null) {
                    sendErrorMessage(a.getMessage());
                }
            }
        });
    }

    private void sendErrorMessage(String errorMessage) {
        signalingInterface.logErrorMessage(errorMessage);
    }
}

/*    public void setIceCandidatesToZero() {
        Map<String, Object> data = new HashMap<>();
        data.put("signaling-type", "ice");
        data.put("ice", null);
        data.put("type", "message");

        // Set ice candidates to null in other user firebase.
        Fire.stream().sendMessageWithBody(otherUserId, new Body(data)).observeOn(RX.main()).doOnComplete(() -> {
            Log.d(TAG, "Set Ice candidates to null on other user message sent");
        }).doOnError(throwable -> {
            String throawbleMessage = throwable.getMessage();
            Log.d(TAG, "Failed to set Ice candidates to null on other user: " + throawbleMessage);
        }).subscribe();

        // Set ice candidates to null in my firebase.
        Fire.stream().sendMessageWithBody(myUserId, new Body(data)).observeOn(RX.main()).doOnComplete(() -> {
            Log.d(TAG, "Set Ice candidates in my firebase to null message sent");
        }).doOnError(throwable -> {
            String throawbleMessage = throwable.getMessage();
            Log.d(TAG, "Failed to set Ice candidates to null in my firebase: " + throawbleMessage);
        }).subscribe();
    }*/