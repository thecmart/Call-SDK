package com.callsdk.sip;

import com.webrtc.call_sdk_firebase_messaging2.FirebaseMessageReceiver;
import com.callsdk.ui.FirebaseQuearyPack.CallUser;
import com.callsdk.ui.SIPMessagingPack.SIPMessageReceiverGatewayInterface;
import com.callsdk.ui.SIPMessagingPack.SIPMessageReceiverGatewayListener;
import com.callsdk.ui.actualCore.CallManager;
import com.callsdk.ui.actualCore.Keys;

import java.util.HashMap;
import java.util.Map;

public class SIPMessageReceiverGateway implements SIPMessageReceiverGatewayInterface {

    FirebaseMessageReceiver firebaseMessageReceiver;


    com.callsdk.ui.SIPMessagingPack.SIPMessageReceiverGatewayListener SIPMessageReceiverGatewayListener;

    // TODO: 1
//     public SIPMessageReceiverGateway(SIPMessageReceiverGatewayInterface sipMessageReceiverGatewayInterface) {
    public SIPMessageReceiverGateway() {

        // Connect to the Firebase message receiver to get the data it receives if they are SIP messages.
        this.firebaseMessageReceiver = FirebaseMessageReceiver.getInstance();
//        this.sipMessageReceiverGatewayInterface = sipMessageReceiverGatewayInterface;
        firebaseMessageReceiver.connectSIPInterfaceEvents(this);
    }

    public void setMessageReceiverGatewayListener(SIPMessageReceiverGatewayListener SIPMessageReceiverGatewayListener) {
        this.SIPMessageReceiverGatewayListener = SIPMessageReceiverGatewayListener;
    }



    // Here the messages are passed on to the CallManager via the sipMessageReceiverGatewayInterface.
    // Individual methods in the sipMessageReceiverGatewayInterface are triggered from their equivalent
    // methods here.

    @Override
    public void startCallFromOtherUserMessageReceived(Map<String, Object> startCallMessage) {
        Integer callType;
        String otherUserId = (String) startCallMessage.get(Keys.MY_USER_ID_KEY);
        Object callTypeObject = startCallMessage.get(Keys.CALL_DASH_TYPE);
        if (callTypeObject instanceof Long) {
            Long f = (Long) callTypeObject;
             callType = f.intValue();
        }
        else
        {
            callType = (Integer) startCallMessage.get(Keys.CALL_DASH_TYPE);
        }
        Object callUser = startCallMessage.get(Keys.MY_USER_OBJECT);
        if (callUser instanceof HashMap) {
            HashMap<String, Object> callUserHashMap = (HashMap<String, Object>) callUser;
            CallUser otherUserCallUserObject = new CallUser();
            otherUserCallUserObject.uid = (String) callUserHashMap.get(Keys.UID);
            otherUserCallUserObject.email = (String) callUserHashMap.get(Keys.EMAIL);
            otherUserCallUserObject.username = (String) callUserHashMap.get(Keys.USERNAME);
            CallManager.getInstance();
            CallManager.setOtherCallUser(otherUserCallUserObject);
        }
        SIPMessageReceiverGatewayListener.onStartCallMessageReceived(otherUserId, callType);
    }

    @Override
    public void otherUserReadyMessageReceived(HashMap<String, Object> otherUserReadyMessage) {
        SIPMessageReceiverGatewayListener.onOtherUserReadyMessageReceived();
    }

    @Override
    public void hangupMessageReceived(HashMap<String, Object> hangupMessageReceived) {
        SIPMessageReceiverGatewayListener.onHangupMessageReceived();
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

        SIPMessageReceiverGatewayListener.onAcceptCallMessageReceived();
    }

    @Override
    public void declineCallMessageReceived(HashMap<String, Object> declineCallMessage) {
        SIPMessageReceiverGatewayListener.onDeclineCallMessageReceived();
    }

    @Override
    public void disconnectWithErrorMessageReceived(HashMap<String, Object> declineCallMessage) {
        SIPMessageReceiverGatewayListener.onDisconnectWithErrorMessageReceived();
    }

    @Override
    public void callCancelled(HashMap<String, Object> cancelCallMessage) {
        SIPMessageReceiverGatewayListener.onCancelCallMessageReceived();
    }

    @Override
    public void requestToSwitchToVideoCallReceived(HashMap<String, Object> requestForVideoCallMessage) {
        SIPMessageReceiverGatewayListener.onRequestToSwitchToVideoCallMessageReceived();
    }

    @Override
    public void requestToVideoCallDenied(HashMap<String, Object> requestForVideoCallDeniedMessage) {
        SIPMessageReceiverGatewayListener.onRequestToSwitchToVideoCallDenied();
    }

    @Override
    public void requestToVideoCallCancelled(HashMap<String, Object> requestForVideoCallCancelled) {
        SIPMessageReceiverGatewayListener.onRequestToSwitchToVideoCallCancelled();
    }
}
