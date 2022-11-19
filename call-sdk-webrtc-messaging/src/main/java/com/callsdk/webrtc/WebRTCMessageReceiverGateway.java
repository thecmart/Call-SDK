package com.callsdk.webrtc;

import com.callsdk.core.actualCore.FirebaseMessageReceiverPack.FirebaseMessageReceiver;
import com.callsdk.core.WebRTCMessagingPack.WebRTCMessageReceiver;
import com.callsdk.core.actualCore.Keys;

import java.util.HashMap;

public class WebRTCMessageReceiverGateway implements WebRTCMessageReceiver {

    private FirebaseMessageReceiver firebaseMessageReceiver;
    com.callsdk.core.WebRTCMessagingPack.WebRTCMessageReceiverGateway webRTCMessageReceiverGateway;

    // Here the messages that have to do with the internal WebRTC code
    public WebRTCMessageReceiverGateway () {

        // Connect to the Firebase message receiver to get the data it receives if they are WebRTC messages.
        this.firebaseMessageReceiver = FirebaseMessageReceiver.getInstance();
        firebaseMessageReceiver.connectWebRTCInterfaceEvents(this);
    }

    @Override
    public void setMessageReceiverGatewayListener(com.callsdk.core.WebRTCMessagingPack.WebRTCMessageReceiverGateway webRTCMessageReceiverGateway) {
        this.webRTCMessageReceiverGateway = webRTCMessageReceiverGateway;
    }

    // Here the messages are passed on to the CallManager via the webRTCMessageReceiverGatewayInterface.
    // These messages are the receiving the offer or answer SDP's and the ICE candidates.
    @Override
    public void iceCandidateReceived(HashMap<String, Object> ice) {
        if (ice.get("ice") instanceof HashMap) {
            HashMap<String, Object> currentIceCandidate = (HashMap<String, Object>) ice.get("ice");
            webRTCMessageReceiverGateway.onIceCandidateReceived(currentIceCandidate);
        }
        else {
            // Here you can respond if there is an error in the data transmission and the ice is not an instance of a hashmap.
        }
    }

    @Override
    public void offerSDPReceived(HashMap<String, Object> offerSDP) {
        String sdp = (String) (offerSDP.get(Keys.DESC));
        webRTCMessageReceiverGateway.onOfferSDPReceived(sdp);
    }

    @Override
    public void answerSDPReceived(HashMap<String, Object> answerSDP) {
        String sdp = (String) (answerSDP.get(Keys.DESC));
        webRTCMessageReceiverGateway.onAnswerSDPReceived(sdp);
    }
}
