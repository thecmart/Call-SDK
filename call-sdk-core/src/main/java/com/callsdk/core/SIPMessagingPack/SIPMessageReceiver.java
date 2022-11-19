package com.callsdk.core.SIPMessagingPack;

import java.util.HashMap;
import java.util.Map;

public interface SIPMessageReceiver {

    // This interface transfers all of the messages from the FirebaseMessageReceiver to the
    // SIPMessageReceiverGateway. SIP means Session Information Protocol. These are all of the
    // messages that involve the call being set up and managed.
    void setMessageReceiverGatewayListener(SIPMessageReceiverGateway SIPMessageReceiverGateway);

    void startCallFromOtherUserMessageReceived(Map<String, Object> message);

    void otherUserReadyMessageReceived(HashMap<String, Object> otherUserReadyMessage);

    void hangupMessageReceived(HashMap<String, Object> hangupMessageReceived);

    void acceptCallMessageReceived(HashMap<String, Object> acceptCallMessage);

    void declineCallMessageReceived(HashMap<String, Object> declineCallMessage);

    void disconnectWithErrorMessageReceived(HashMap<String, Object> declineCallMessage);

    void callCancelled(HashMap<String, Object> cancelCallMessage);

    void requestToSwitchToVideoCallReceived(HashMap<String, Object> requestForVideoCallMessage);

    void requestToVideoCallDenied(HashMap<String, Object> requestForVideoCallDeniedMessage);

    void requestToVideoCallCancelled(HashMap<String, Object> requestForVideoCallCancelled);

    void declineCallUserBusyMessageReceived(HashMap<String, Object> declineCallBusyMessage);

    void reportOtherUserOnlineReceived(HashMap<String, Object> reportOtherUserOnline);
}
