package com.callsdk.ui;

public interface SIPMessageReceiverGatewayInterface {

    void onStartCallMessageReceived(String otherUserId);

    void onOtherUserReadyMessageReceived();

    void onHangupMessageReceived();
}
