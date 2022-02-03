package com.callsdk.ui;

import java.util.HashMap;

public class SIPMessageReceiverGateway implements SIPMessageReceiverInterface {

    FirebaseMessageReceiver firebaseMessageReceiver;
    SIPMessageReceiverGatewayInterface sipMessageReceiverGatewayInterface;

    public SIPMessageReceiverGateway(SIPMessageReceiverGatewayInterface sipMessageReceiverGatewayInterface) {

        this.firebaseMessageReceiver = FirebaseMessageReceiver.getInstance();
        this.sipMessageReceiverGatewayInterface = sipMessageReceiverGatewayInterface;
        firebaseMessageReceiver.connectSIPInterfaceEvents(this);
    }

    @Override
    public void startCallFromOtherUserMessageReceived(HashMap<String, Object> startCallMessage) {
        String otherUserId = (String) startCallMessage.get("myUserId");
        sipMessageReceiverGatewayInterface.onStartCallMessageReceived(otherUserId);
    }

    @Override
    public void otherUserReadyMessageReceived(HashMap<String, Object> otherUserReadyMessage) {
        sipMessageReceiverGatewayInterface.onOtherUserReadyMessageReceived();
    }

    @Override
    public void hangupMessageReceived(HashMap<String, Object> hangupMessageReceived) {
        sipMessageReceiverGatewayInterface.onHangupMessageReceived();
    }
}
