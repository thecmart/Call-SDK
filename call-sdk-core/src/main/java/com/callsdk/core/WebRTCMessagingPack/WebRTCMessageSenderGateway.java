package com.callsdk.core.WebRTCMessagingPack;

import org.webrtc.SessionDescription;

import java.util.Map;

public interface WebRTCMessageSenderGateway {

    void sendOffer(SessionDescription sessionDescription);

    void sendAnswer(SessionDescription sessionDescription);

    void sendIceCandidates(Map<String, Object> ice);
}
