package com.callsdk.ui;

import java.util.HashMap;

public class WebRTCMessageReceiverGateway implements WebRTCMessageReceiverInterface {

    private FirebaseMessageReceiver firebaseMessageReceiver;
    private WebRTCMessageReceiverGatewayInterface webRTCMessageReceiverGatewayInterface;

    // Here the messages that have to do with the internal WebRTC code
    public WebRTCMessageReceiverGateway (WebRTCMessageReceiverGatewayInterface webRTCMessageReceiverGatewayInterface) {

        // Connect to the Firebase message receiver to get the data it receives if they are WebRTC messages.
        this.webRTCMessageReceiverGatewayInterface = webRTCMessageReceiverGatewayInterface;
        this.firebaseMessageReceiver = FirebaseMessageReceiver.getInstance();
        firebaseMessageReceiver.connectWebRTCInterfaceEvents(this);
    }

    // Here the messages are passed on to the CallManager via the webRTCMessageReceiverGatewayInterface.
    // These messages are the receiving the offer or answer SDP's and the ICE candidates.
    @Override
    public void iceCandidateReceived(HashMap<String, Object> ice) {
        HashMap<String, Object> currentIceCandidate = (HashMap<String, Object>) ice.get("ice");
        webRTCMessageReceiverGatewayInterface.onIceCandidateReceived(currentIceCandidate);
    }


    @Override
    public void offerSDPReceived(HashMap<String, Object> offerSDP) {
        String sdp = (String) (offerSDP.get("desc"));
        webRTCMessageReceiverGatewayInterface.onOfferSDPReceived(sdp);
    }

    @Override
    public void answerSDPReceived(HashMap<String, Object> answerSDP) {
        String sdp = (String) (answerSDP.get("desc"));
        webRTCMessageReceiverGatewayInterface.onAnswerSDPReceived(sdp);
    }
}
