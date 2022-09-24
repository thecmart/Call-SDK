package com.callsdk.sip;

import com.callsdk.call_sdk_firebase_messaging.FirebaseMessageSender;
import com.callsdk.actualCore.CallManager;
import com.callsdk.actualCore.Keys;

import java.util.HashMap;
import java.util.Map;

import firestream.chat.namespace.Fire;

public class SIPMessageSenderGateway implements com.callsdk.SIPMessagingPack.SIPMessageSenderGateway {

    FirebaseMessageSender firebaseMessageSender = new FirebaseMessageSender();

    protected String otherUserId() {
        return CallManager.getInstance().getOtherCallUser().getUid();
    }

    // Here the data that is to be sent to the other user is packaged for the firebase sending method.

    public void sendMessageToStartCall(Integer callType) {
        Map<String, Object> data = new HashMap<>();
        data.put(Keys.TYPE, Keys.MESSAGE);
        data.put(Keys.CALL_DASH_TYPE, callType);
        data.put(Keys.MY_USER_ID_KEY, Fire.stream().currentUserId());
        data.put(Keys.MY_USER_OBJECT, CallManager.getInstance().getMyCallUserObject());
        data.put(Keys.SIGNALING_TYPE, Keys.START_CALL);
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
    }

    @Override
    public void reportBeingOnline() {
        Map<String, Object> data = new HashMap<>();
        data.put(Keys.TYPE, Keys.MESSAGE);
        data.put(Keys.SIGNALING_TYPE, Keys.ONLINE_REPORT);
        data.put(Keys.MY_USER_ID_KEY, Fire.stream().currentUserId());
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
    }

    public void notifyOtherUserReady() {
        Map<String, Object> data = new HashMap<>();
        data.put(Keys.SIGNALING_TYPE, Keys.NOTIFY_OTHER_USER_READY);
        data.put(Keys.CALL, Fire.stream().currentUserId());
        data.put(Keys.TYPE, Keys.MESSAGE);
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
    }

    public void hangup() {
        Map<String, Object> data = new HashMap<>();
        data.put(Keys.SIGNALING_TYPE, Keys.HANGUP);
        data.put(Keys.CALL, null);
        data.put(Keys.TYPE, Keys.MESSAGE);
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
    }

    public void acceptCall() {
        Map<String, Object> data = new HashMap<>();
        data.put(Keys.TYPE, Keys.MESSAGE);
        data.put(Keys.SIGNALING_TYPE, Keys.ACCEPT_CALL);
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
    }

    public void declineCall() {
        Map<String, Object> data = new HashMap<>();
        data.put(Keys.TYPE, Keys.MESSAGE);
        data.put(Keys.SIGNALING_TYPE, Keys.DECLINE_CALL);
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
    }

    public void disconnectWithError() {
        Map<String, Object> data = new HashMap<>();
        data.put(Keys.TYPE, Keys.MESSAGE);
        data.put(Keys.SIGNALING_TYPE, Keys.DISCONNECT_WITH_ERROR);
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
    }

    public void cancelCall() {
        Map<String, Object> data = new HashMap<>();
        data.put(Keys.TYPE, Keys.MESSAGE);
        data.put(Keys.SIGNALING_TYPE, Keys.CALL_CANCELLED);
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
    }

    public void sendRequestToSwitchToVideoCall() {
        Map<String, Object> data = new HashMap<>();
        data.put(Keys.TYPE, Keys.MESSAGE);
        data.put(Keys.SIGNALING_TYPE, Keys.REQUEST_SWITCH_TO_VIDEO_CALL);
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
    }

    public void videoCallRequestDeclined() {
        Map<String, Object> data = new HashMap<>();
        data.put(Keys.TYPE, Keys.MESSAGE);
        data.put(Keys.SIGNALING_TYPE, Keys.REQUEST_VIDEO_CALL_DENIED);
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
    }

    public void cancelRequestForVideoCall() {
        Map<String, Object> data = new HashMap<>();
        data.put(Keys.TYPE, Keys.MESSAGE);
        data.put(Keys.SIGNALING_TYPE, Keys.REQUEST_VIDEO_CALL_CANCELLED);
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
    }

    public void declineCallBecauseBusy(String userId) {
        Map<String, Object> data = new HashMap<>();
        data.put(Keys.TYPE, Keys.MESSAGE);
        data.put(Keys.SIGNALING_TYPE, Keys.DECLINE_CALL_USER_BUSY);
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
    }
}

