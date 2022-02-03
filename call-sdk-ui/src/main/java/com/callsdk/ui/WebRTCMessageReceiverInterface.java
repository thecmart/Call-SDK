package com.callsdk.ui;

import java.util.HashMap;

public interface WebRTCMessageReceiverInterface {

    void iceCandidateReceived(HashMap<String, Object> ice);

    void offerSDPReceived(HashMap<String, Object> offerSDP);

    void answerSDPReceived(HashMap<String, Object> answerSDP);
}
