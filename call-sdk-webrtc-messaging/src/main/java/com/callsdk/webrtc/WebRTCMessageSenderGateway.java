package com.callsdk.webrtc;

import com.callsdk.core.actualCore.CallManager;
import com.callsdk.call_sdk_firebase_messaging.FirebaseMessageSender;
import com.callsdk.core.actualCore.Keys;

import org.webrtc.SessionDescription;

import java.util.HashMap;
import java.util.Map;

public class WebRTCMessageSenderGateway implements com.callsdk.core.WebRTCMessagingPack.WebRTCMessageSenderGateway {

    protected FirebaseMessageSender firebaseMessageSender = new FirebaseMessageSender();

    // Every time a message is sent, the other user is checked by this class.

    public String otherUserId() {
        return CallManager.getInstance().getOtherCallUser().getUid();
    }

    // Here the WebRTC data that is to be sent to the other user is packaged for the firebase sender method.

    public void sendOffer(SessionDescription sessionDescription) {
        Map<String, Object> sdp = new HashMap<>();
        sdp.put(Keys.SIGNALING_TYPE, Keys.OFFER_SDP);
        sdp.put(Keys.DESC, sessionDescription.description);
        sdp.put(Keys.TYPE, Keys.MESSAGE);
        sendMessage(sdp);
    }

    public void sendAnswer(SessionDescription sessionDescription) {
        Map<String, Object> sdp = new HashMap<>();
        sdp.put(Keys.SIGNALING_TYPE, Keys.ANSWER_SDP);
        sdp.put(Keys.DESC, sessionDescription.description);
        sdp.put(Keys.TYPE, Keys.MESSAGE);
        sendMessage(sdp);
    }

    public void sendIceCandidates(Map<String, Object> ice) {
        Map<String, Object> currentIceCandidate = new HashMap<>();
        currentIceCandidate.put(Keys.SIGNALING_TYPE, Keys.ICE);
        currentIceCandidate.put(Keys.ICE, ice);
        currentIceCandidate.put(Keys.TYPE, Keys.MESSAGE);
        sendMessage(currentIceCandidate);
    }

    // This actually contacts the firebaseMessageSender and sends the message.

    private void sendMessage(Map<String, Object> data) {
        if (otherUserId() != null) {
            firebaseMessageSender.sendMessageToFirebase(otherUserId(), data);
        }
    }
}