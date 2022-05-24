package com.callsdk.ui.WebRTCMessagingPack;

import com.callsdk.ui.actualCore.CallManager;
import com.callsdk.ui.FirebasePack.FirebaseMessageSender;
import com.callsdk.ui.actualCore.Keys;

import org.webrtc.SessionDescription;

import java.util.HashMap;
import java.util.Map;

public class WebRTCMessageSenderGateway {

    FirebaseMessageSender firebaseMessageSender = new FirebaseMessageSender();

    public String otherUserId() {
        return CallManager.getInstance().getOtherUserId();
    }

    // Here the WebRTC data that is to be sent to the other user is packaged for the firebase sender method.

    public void sendOffer(SessionDescription sessionDescription) {
        Map<String, Object> sdp = new HashMap<>();
        sdp.put("signaling-type", Keys.OFFER_SDP);
        sdp.put("desc", sessionDescription.description);
        sdp.put("type", "message");
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), sdp);
    }

    public void sendAnswer(SessionDescription sessionDescription) {
        Map<String, Object> sdp = new HashMap<>();
        sdp.put("signaling-type", Keys.ANSWER_SDP);
        sdp.put("desc", sessionDescription.description);
        sdp.put("type", "message");
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), sdp);
    }

    public void sendIceCandidates(Map<String, Object> ice) {
        Map<String, Object> currentIceCandidate = new HashMap<>();
        currentIceCandidate.put("signaling-type", Keys.ICE);
        currentIceCandidate.put("ice", ice);
        currentIceCandidate.put("type", "message");
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), currentIceCandidate);
    }
}
