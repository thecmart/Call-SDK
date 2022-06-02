package com.callsdk.ui.WebRTCMessagingPack;

import com.callsdk.ui.FirebasePack.FirebaseMessageReceiver;
import com.callsdk.ui.actualCore.Keys;

import java.util.HashMap;

public class WebRTCMessageReceiverGateway implements WebRTCMessageReceiverInterface {

    private FirebaseMessageReceiver firebaseMessageReceiver;
    private WebRTCMessageReceiverGatewayInterface webRTCMessageReceiverGateway;

    // Here the messages that have to do with the internal WebRTC code
    public WebRTCMessageReceiverGateway (WebRTCMessageReceiverGatewayInterface webRTCMessageReceiverGateway) {

        // Connect to the Firebase message receiver to get the data it receives if they are WebRTC messages.
        this.webRTCMessageReceiverGateway = webRTCMessageReceiverGateway;
        this.firebaseMessageReceiver = FirebaseMessageReceiver.getInstance();
        firebaseMessageReceiver.connectWebRTCInterfaceEvents(this);
    }

    // Here the messages are passed on to the CallManager via the webRTCMessageReceiverGatewayInterface.
    // These messages are the receiving the offer or answer SDP's and the ICE candidates.
    @Override
    public void iceCandidateReceived(HashMap<String, Object> ice) {
        HashMap<String, Object> currentIceCandidate = (HashMap<String, Object>) ice.get("ice");
        webRTCMessageReceiverGateway.onIceCandidateReceived(currentIceCandidate);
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
