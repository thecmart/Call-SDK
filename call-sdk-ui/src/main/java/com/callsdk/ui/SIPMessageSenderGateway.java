package com.callsdk.ui;

import java.util.HashMap;
import java.util.Map;

import firestream.chat.namespace.Fire;

public class SIPMessageSenderGateway {

    FirebaseMessageSender firebaseMessageSender = new FirebaseMessageSender();

    public String otherUserId() {
        return CallManager.getInstance().getOtherUserId();
    }

    // Here the data that is to be sent to the other user is packaged for the firebase methods.

    public void sendMessageToStartCall(Integer callType) {
        Map<String, Object> data = new HashMap<>();
        data.put("type", "message");
        data.put("call-type", callType);
        data.put("myUserId", Fire.stream().currentUserId());
        data.put("signaling-type", Keys.START_CALL);
        firebaseMessageSender.sendMessageToStartCall(otherUserId(), data);
    }

    public void notifyOtherUserReady() {
        Map<String, Object> data = new HashMap<>();
        data.put("signaling-type", Keys.NOTIFY_OTHER_USER_READY);
        data.put("call", Fire.stream().currentUserId());
        data.put("type", "message");
        firebaseMessageSender.notifyOtherUserReady(otherUserId(), data);
    }

    public void hangup() {
        Map<String, Object> data = new HashMap<>();
        data.put("signaling-type", Keys.HANGUP);
        data.put("call", null);
        data.put("type", "message");
        firebaseMessageSender.hangup(otherUserId(), data);
    }
}

