package com.callsdk.core.WebRTCMessagingPack;

import java.util.HashMap;

public interface WebRTCMessageReceiverGateway {

    // Here the WebRTC messages are transmitted from the WebRTC message receiver gateway to the CallManager.

    void setWebRTCMessageReceiverGateway(WebRTCMessageReceiver webRTCMessageReceiverGatewayListener);

    void onIceCandidateReceived(HashMap<String, Object> currentIceCandidate);

    void onOfferSDPReceived(String sdp);

    void onAnswerSDPReceived(String sdp);
}
