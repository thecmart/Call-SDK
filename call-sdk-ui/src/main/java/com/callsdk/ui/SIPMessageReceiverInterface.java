package com.callsdk.ui;

import java.util.HashMap;

public interface SIPMessageReceiverInterface {

    // This interface transfers all of the messages from the FirebaseMessageReceiver to the
    // SIPMessageReceiverGateway. SIP means Session Information Protocol. These are all of the
    // messages that involve the call being set up and managed.

    void startCallFromOtherUserMessageReceived(HashMap<String, Object> startCallMessage);

    void otherUserReadyMessageReceived(HashMap<String, Object> otherUserReadyMessage);

    void hangupMessageReceived(HashMap<String, Object> hangupMessageReceived);

    void acceptCallMessageReceived(HashMap<String, Object> acceptCallMessage);

    void declineCallMessageReceived(HashMap<String, Object> declineCallMessage);

    void disconnectWithErrorMessageReceived(HashMap<String, Object> declineCallMessage);

    void callCancelled(HashMap<String, Object> cancelCallMessage);

    void requestToSwitchToVideoCallReceived(HashMap<String, Object> requestForVideoCallMessage);

    void requestToVideoCallDenied(HashMap<String, Object> requestForVideoCallDeniedMessage);

    void requestToVideoCallCancelled(HashMap<String, Object> requestForVideoCallCancelled);
}
