package com.callsdk.ui;

import java.util.HashMap;

public class WebRTCMessageReceiverGateway implements WebRTCMessageReceiverInterface {

    private FirebaseMessageReceiver firebaseMessageReceiver;
    private WebRTCMessageReceiverGatewayInterface webRTCMessageReceiverGatewayInterface;

    public WebRTCMessageReceiverGateway (WebRTCMessageReceiverGatewayInterface webRTCMessageReceiverGatewayInterface) {
        this.webRTCMessageReceiverGatewayInterface = webRTCMessageReceiverGatewayInterface;
        this.firebaseMessageReceiver = FirebaseMessageReceiver.getInstance();
        firebaseMessageReceiver.connectWebRTCInterfaceEvents(this);
    }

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
