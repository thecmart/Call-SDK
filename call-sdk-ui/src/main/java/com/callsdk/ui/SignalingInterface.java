package com.callsdk.ui;

import java.util.HashMap;

public interface SignalingInterface {

    void offerReceived(String sdp);

    void answerReceived(String sdp);

    void iceCandidatesReceived(HashMap<String, Object> iceList);

    void remoteHangup();

    void logErrorMessage(String errorMessage);

}