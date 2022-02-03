package com.callsdk.ui;

import java.util.HashMap;

public interface WebRTCMessageReceiverGatewayInterface {

    void onIceCandidateReceived(HashMap<String, Object> currentIceCandidate);

    void onOfferSDPReceived(String sdp);

    void onAnswerSDPReceived(String sdp);
}
