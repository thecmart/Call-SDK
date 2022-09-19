package com.callsdk.SIPMessagingPack;

import java.util.HashMap;

public interface SIPMessageReceiverGateway {

    // This interface transfers all of the messages from the SIPMessageReceiverGateway to the
    // Call Manager. SIP means Session Information Protocol. These are all of the
    // messages that involve the call being set up and managed.

    void onStartCallMessageReceived(String otherUserId, Integer callType);

    void onOtherUserReadyMessageReceived();

    void onHangupMessageReceived();

    void onAcceptCallMessageReceived();

    void onDeclineCallMessageReceived();

    void onDisconnectWithErrorMessageReceived();

    void onCancelCallMessageReceived();

    void onRequestToSwitchToVideoCallMessageReceived();

    void onRequestToSwitchToVideoCallDenied();

    void onRequestToSwitchToVideoCallCancelled();

    void onDeclineCallUserBusyMessageReceived();

    void onReportOtherUserOnlineMessageReceived(HashMap<String, Object> reportOtherUserOnlineMessage);
}
