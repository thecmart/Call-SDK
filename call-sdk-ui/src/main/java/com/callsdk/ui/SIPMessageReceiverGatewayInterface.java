package com.callsdk.ui;

public interface SIPMessageReceiverGatewayInterface {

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
}
