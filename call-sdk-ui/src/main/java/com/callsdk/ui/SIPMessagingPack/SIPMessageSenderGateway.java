package com.callsdk.ui.SIPMessagingPack;

import com.callsdk.ui.actualCore.CallManager;
import com.callsdk.ui.FirebasePack.FirebaseMessageSender;
import com.callsdk.ui.actualCore.Keys;

import java.util.HashMap;
import java.util.Map;

import firestream.chat.namespace.Fire;

public class SIPMessageSenderGateway {

    FirebaseMessageSender firebaseMessageSender = new FirebaseMessageSender();

    public String otherUserId() {
        return CallManager.getInstance().getOtherUserId();
    }

    // Here the data that is to be sent to the other user is packaged for the firebase sending method.

    public void sendMessageToStartCall(Integer callType) {
        Map<String, Object> data = new HashMap<>();
        data.put("type", "message");
        data.put("call-type", callType);
        data.put("myUserId", Fire.stream().currentUserId());
        data.put("myUserObject", CallManager.getInstance().getMyCallUserObject());
        data.put("signaling-type", Keys.START_CALL);
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
    }

    public void notifyOtherUserReady() {
        Map<String, Object> data = new HashMap<>();
        data.put("signaling-type", Keys.NOTIFY_OTHER_USER_READY);
        data.put("call", Fire.stream().currentUserId());
        data.put("type", "message");
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
    }

    public void hangup() {
        Map<String, Object> data = new HashMap<>();
        data.put("signaling-type", Keys.HANGUP);
        data.put("call", null);
        data.put("type", "message");
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
    }

    public void acceptCall() {
        Map<String, Object> data = new HashMap<>();
        data.put("type", "message");
        data.put("signaling-type", Keys.ACCEPT_CALL);
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
    }

    public void declineCall() {
        Map<String, Object> data = new HashMap<>();
        data.put("type", "message");
        data.put("signaling-type", Keys.DECLINE_CALL);
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
    }

    public void disconnectWithError() {
        Map<String, Object> data = new HashMap<>();
        data.put("type", "message");
        data.put("signaling-type", Keys.DISCONNECT_WITH_ERROR);
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
    }

    public void cancelCall() {
        Map<String, Object> data = new HashMap<>();
        data.put("type", "message");
        data.put("signaling-type", Keys.CALL_CANCELLED);
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
    }

    public void sendRequestToSwitchToVideoCall() {
        Map<String, Object> data = new HashMap<>();
        data.put("type", "message");
        data.put("signaling-type", Keys.REQUEST_SWITCH_TO_VIDEO_CALL);
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
    }

    public void videoCallRequestDeclined() {
        Map<String, Object> data = new HashMap<>();
        data.put("type", "message");
        data.put("signaling-type", Keys.REQUEST_VIDEO_CALL_DENIED);
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
    }

    public void cancelRequestForVideoCall() {
        Map<String, Object> data = new HashMap<>();
        data.put("type", "message");
        data.put("signaling-type", Keys.REQUEST_VIDEO_CALL_CANCELLED);
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
    }
}

