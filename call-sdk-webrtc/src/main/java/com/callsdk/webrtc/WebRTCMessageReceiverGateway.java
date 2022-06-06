package com.callsdk.webrtc;

import com.webrtc.call_sdk_firebase_messaging2.FirebaseMessageReceiver;
import com.callsdk.ui.WebRTCMessagingPack.WebRTCMessageReceiverGatewayListener;
import com.callsdk.ui.WebRTCMessagingPack.WebRTCMessageReceiverGatewayInterface;
import com.callsdk.ui.actualCore.Keys;

import java.util.HashMap;

public class WebRTCMessageReceiverGateway implements WebRTCMessageReceiverGatewayInterface {

    private FirebaseMessageReceiver firebaseMessageReceiver;
    com.callsdk.ui.WebRTCMessagingPack.WebRTCMessageReceiverGatewayListener webRTCMessageReceiverGatewayListener;

    // Here the messages that have to do with the internal WebRTC code
    public WebRTCMessageReceiverGateway () {

        // Connect to the Firebase message receiver to get the data it receives if they are WebRTC messages.
        this.firebaseMessageReceiver = FirebaseMessageReceiver.getInstance();
        firebaseMessageReceiver.connectWebRTCInterfaceEvents(this);
    }

    @Override
    public void setMessageReceiverGatewayListener(WebRTCMessageReceiverGatewayListener webRTCMessageReceiverGatewayListener) {
        this.webRTCMessageReceiverGatewayListener = webRTCMessageReceiverGatewayListener;
    }

    // Here the messages are passed on to the CallManager via the webRTCMessageReceiverGatewayInterface.
    // These messages are the receiving the offer or answer SDP's and the ICE candidates.
    @Override
    public void iceCandidateReceived(HashMap<String, Object> ice) {
        HashMap<String, Object> currentIceCandidate = (HashMap<String, Object>) ice.get("ice");
        webRTCMessageReceiverGatewayListener.onIceCandidateReceived(currentIceCandidate);
    }

    @Override
    public void offerSDPReceived(HashMap<String, Object> offerSDP) {
        String sdp = (String) (offerSDP.get(Keys.DESC));
        webRTCMessageReceiverGatewayListener.onOfferSDPReceived(sdp);
    }

    @Override
    public void answerSDPReceived(HashMap<String, Object> answerSDP) {
        String sdp = (String) (answerSDP.get(Keys.DESC));
        webRTCMessageReceiverGatewayListener.onAnswerSDPReceived(sdp);
    }
}
