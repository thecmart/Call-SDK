package com.callsdk.core.WebRTCMessagingPack;

import java.util.HashMap;

public interface WebRTCMessageReceiver {

    // Here the WebRTC messages are transmitted from the Firebase message Receiver to the WebRTC message receiver gateway.

    void setMessageReceiverGatewayListener(WebRTCMessageReceiverGateway webRTCMessageReceiverGateway);

    void iceCandidateReceived(HashMap<String, Object> ice);

    void offerSDPReceived(HashMap<String, Object> offerSDP);

    void answerSDPReceived(HashMap<String, Object> answerSDP);
}
