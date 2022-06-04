package com.callsdk.ui.WebRTCMessagingPack;

import org.webrtc.SessionDescription;

import java.util.Map;

public interface WebRTCMessageSenderGatewayInterface {

    void sendOffer(SessionDescription sessionDescription);

    void sendAnswer(SessionDescription sessionDescription);

    void sendIceCandidates(Map<String, Object> ice);
}
