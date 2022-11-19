package com.callsdk.core.SIPMessagingPack;

public interface SIPMessageSenderGateway {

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

    void declineCallBecauseBusy(String userId);

    void reportBeingOnline();
}
