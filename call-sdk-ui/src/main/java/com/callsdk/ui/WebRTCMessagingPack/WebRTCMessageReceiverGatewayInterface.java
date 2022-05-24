package com.callsdk.ui.WebRTCMessagingPack;

import java.util.HashMap;

public interface WebRTCMessageReceiverGatewayInterface {

    // Here the WebRTC messages are transmitted from the WebRTC message receiver gateway to the CallManager.

    void onIceCandidateReceived(HashMap<String, Object> currentIceCandidate);

    void onOfferSDPReceived(String sdp);

    void onAnswerSDPReceived(String sdp);
}
