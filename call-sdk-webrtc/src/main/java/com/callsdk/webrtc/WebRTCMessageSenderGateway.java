package com.callsdk.webrtc;

import com.callsdk.ui.WebRTCMessagingPack.WebRTCMessageSenderGatewayInterface;
import com.callsdk.ui.actualCore.CallManager;
import com.webrtc.call_sdk_firebase_messaging2.FirebaseMessageSender;
import com.callsdk.ui.actualCore.Keys;

import org.webrtc.SessionDescription;

import java.util.HashMap;
import java.util.Map;

public class WebRTCMessageSenderGateway implements WebRTCMessageSenderGatewayInterface {

    FirebaseMessageSender firebaseMessageSender = new FirebaseMessageSender();

    public String otherUserId() {
        return CallManager.getInstance().getOtherUserId();
    }

    // Here the WebRTC data that is to be sent to the other user is packaged for the firebase sender method.

    public void sendOffer(SessionDescription sessionDescription) {
        Map<String, Object> sdp = new HashMap<>();
        sdp.put(Keys.SIGNALING_TYPE, Keys.OFFER_SDP);
        sdp.put(Keys.DESC, sessionDescription.description);
        sdp.put(Keys.TYPE, Keys.MESSAGE);
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), sdp);
    }

    public void sendAnswer(SessionDescription sessionDescription) {
        Map<String, Object> sdp = new HashMap<>();
        sdp.put(Keys.SIGNALING_TYPE, Keys.ANSWER_SDP);
        sdp.put(Keys.DESC, sessionDescription.description);
        sdp.put(Keys.TYPE, Keys.MESSAGE);
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), sdp);
    }

    public void sendIceCandidates(Map<String, Object> ice) {
        Map<String, Object> currentIceCandidate = new HashMap<>();
        currentIceCandidate.put(Keys.SIGNALING_TYPE, Keys.ICE);
        currentIceCandidate.put(Keys.ICE, ice);
        currentIceCandidate.put(Keys.TYPE, Keys.MESSAGE);
        firebaseMessageSender.sendMessageToFirebase(otherUserId(), currentIceCandidate);
    }
}
