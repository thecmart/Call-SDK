package com.callsdk.ui;

import java.util.HashMap;

public class SIPMessageReceiverGateway implements SIPMessageReceiverInterface {

    FirebaseMessageReceiver firebaseMessageReceiver;
    SIPMessageReceiverGatewayInterface sipMessageReceiverGatewayInterface;

    public SIPMessageReceiverGateway(SIPMessageReceiverGatewayInterface sipMessageReceiverGatewayInterface) {

        // Connect to the Firebase message receiver to get the data it receives if they are SIP messages.
        this.firebaseMessageReceiver = FirebaseMessageReceiver.getInstance();
        this.sipMessageReceiverGatewayInterface = sipMessageReceiverGatewayInterface;
        firebaseMessageReceiver.connectSIPInterfaceEvents(this);
    }

    // Here the messages are passed on to the CallManager via the sipMessageReceiverGatewayInterface.
    @Override
    public void startCallFromOtherUserMessageReceived(HashMap<String, Object> startCallMessage) {
        String otherUserId = (String) startCallMessage.get("myUserId");
        Integer callType = (Integer) startCallMessage.get("call-type");
        sipMessageReceiverGatewayInterface.onStartCallMessageReceived(otherUserId, callType);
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
