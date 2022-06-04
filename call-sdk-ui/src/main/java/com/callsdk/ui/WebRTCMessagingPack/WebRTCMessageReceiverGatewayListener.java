package com.callsdk.ui.WebRTCMessagingPack;

import java.util.HashMap;

public interface WebRTCMessageReceiverGatewayListener {

    // Here the WebRTC messages are transmitted from the WebRTC message receiver gateway to the CallManager.

    void setWebRTCMessageReceiverGateway(WebRTCMessageReceiverGatewayInterface webRTCMessageReceiverGatewayListener);

    void onIceCandidateReceived(HashMap<String, Object> currentIceCandidate);

    void onOfferSDPReceived(String sdp);

    void onAnswerSDPReceived(String sdp);
}
