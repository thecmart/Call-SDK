package com.callsdk.ui.SIPMessagingPack;

public interface SIPMessageSenderGatewayInterface {

    void sendMessageToStartCall(Integer callType);

    void notifyOtherUserReady();

    void hangup();

    void acceptCall();

    void declineCall();

    void disconnectWithError();

    void cancelCall();

    void sendRequestToSwitchToVideoCall();

    void videoCallRequestDeclined();

    void cancelRequestForVideoCall();
}
