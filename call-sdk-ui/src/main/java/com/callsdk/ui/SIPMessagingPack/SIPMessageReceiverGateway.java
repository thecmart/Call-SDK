package com.callsdk.ui.SIPMessagingPack;

import com.callsdk.ui.actualCore.CallManager;
import com.callsdk.ui.FirebasePack.FirebaseMessageReceiver;
import com.callsdk.ui.FirebaseQuearyPack.CallUser;

import java.util.HashMap;
import java.util.Map;

public class SIPMessageReceiverGateway implements MessageReceiverGateway {

    FirebaseMessageReceiver firebaseMessageReceiver;


    MessageReceiverGatewayListener messageReceiverGatewayListener;

    // TODO: 1
//     public SIPMessageReceiverGateway(SIPMessageReceiverGatewayInterface sipMessageReceiverGatewayInterface) {
    public SIPMessageReceiverGateway() {

        // Connect to the Firebase message receiver to get the data it receives if they are SIP messages.
        this.firebaseMessageReceiver = FirebaseMessageReceiver.getInstance();
//        this.sipMessageReceiverGatewayInterface = sipMessageReceiverGatewayInterface;
        firebaseMessageReceiver.connectSIPInterfaceEvents(this);
    }

    public void setMessageReceiverGatewayListener(MessageReceiverGatewayListener messageReceiverGatewayListener) {
        this.messageReceiverGatewayListener = messageReceiverGatewayListener;
    }



    // Here the messages are passed on to the CallManager via the sipMessageReceiverGatewayInterface.
    // Individual methods in the sipMessageReceiverGatewayInterface are triggered from their equivalent
    // methods here.

    @Override
    public void startCallFromOtherUserMessageReceived(Map<String, Object> startCallMessage) {
        Integer callType;
        String otherUserId = (String) startCallMessage.get("myUserId");
        Object callTypeObject = startCallMessage.get("call-type");
        if (callTypeObject instanceof Long) {
            Long f = (Long) callTypeObject;
             callType = f.intValue();
        }
        else
        {
            callType = (Integer) startCallMessage.get("call-type");
        }
        Object callUser = startCallMessage.get("myUserObject");
        if (callUser instanceof HashMap) {
            HashMap<String, Object> callUserHashMap = (HashMap<String, Object>) callUser;
            CallUser otherUserCallUserObject = new CallUser();
            otherUserCallUserObject.uid = (String) callUserHashMap.get("uid");
            otherUserCallUserObject.email = (String) callUserHashMap.get("email");
            otherUserCallUserObject.username = (String) callUserHashMap.get("username");
            CallManager.getInstance();
            CallManager.setOtherCallUser(otherUserCallUserObject);
        }
        messageReceiverGatewayListener.onStartCallMessageReceived(otherUserId, callType);
    }

    @Override
    public void otherUserReadyMessageReceived(HashMap<String, Object> otherUserReadyMessage) {
        messageReceiverGatewayListener.onOtherUserReadyMessageReceived();
    }

    @Override
    public void hangupMessageReceived(HashMap<String, Object> hangupMessageReceived) {
        messageReceiverGatewayListener.onHangupMessageReceived();
    }

    @Override
    public void acceptCallMessageReceived(HashMap<String, Object> acceptCallMessage) {


/*        Integer callType;
        String otherUserId = (String) acceptCallMessage.get("myUserId");
        Object callTypeObject = acceptCallMessage.get("call-type");
        if (callTypeObject instanceof Long) {
            Long f = (Long) callTypeObject;
            callType = f.intValue();
        }
        else
        {
            callType = (Integer) acceptCallMessage.get("call-type");
        }*/

        messageReceiverGatewayListener.onAcceptCallMessageReceived();
    }

    @Override
    public void declineCallMessageReceived(HashMap<String, Object> declineCallMessage) {
        messageReceiverGatewayListener.onDeclineCallMessageReceived();
    }

    @Override
    public void disconnectWithErrorMessageReceived(HashMap<String, Object> declineCallMessage) {
        messageReceiverGatewayListener.onDisconnectWithErrorMessageReceived();
    }

    @Override
    public void callCancelled(HashMap<String, Object> cancelCallMessage) {
        messageReceiverGatewayListener.onCancelCallMessageReceived();
    }

    @Override
    public void requestToSwitchToVideoCallReceived(HashMap<String, Object> requestForVideoCallMessage) {
        messageReceiverGatewayListener.onRequestToSwitchToVideoCallMessageReceived();
    }

    @Override
    public void requestToVideoCallDenied(HashMap<String, Object> requestForVideoCallDeniedMessage) {
        messageReceiverGatewayListener.onRequestToSwitchToVideoCallDenied();
    }

    @Override
    public void requestToVideoCallCancelled(HashMap<String, Object> requestForVideoCallCancelled) {
        messageReceiverGatewayListener.onRequestToSwitchToVideoCallCancelled();
    }
}
