package com.callsdk.sip;

import com.callsdk.SIPMessagingPack.SIPMessageReceiver;
import com.callsdk.actualCore.CallManager;
import com.callsdk.actualCore.CallUser;
import com.callsdk.actualCore.Keys;
import com.callsdk.call_sdk_firebase_messaging.FirebaseMessageReceiver;

import java.util.HashMap;
import java.util.Map;

public class SIPMessageReceiverGateway implements SIPMessageReceiver {

    protected FirebaseMessageReceiver firebaseMessageReceiver;

    com.callsdk.SIPMessagingPack.SIPMessageReceiverGateway SIPMessageReceiverGateway;

        // public SIPMessageReceiverGateway(SIPMessageReceiverGatewayInterface sipMessageReceiverGatewayInterface) {
    public SIPMessageReceiverGateway() {

        // Connect to the Firebase message receiver to get the data it receives if they are SIP messages.
        this.firebaseMessageReceiver = FirebaseMessageReceiver.getInstance();
        // this.sipMessageReceiverGatewayInterface = sipMessageReceiverGatewayInterface;
        firebaseMessageReceiver.connectSIPInterfaceEvents(this);
    }

    public void setMessageReceiverGatewayListener(com.callsdk.SIPMessagingPack.SIPMessageReceiverGateway SIPMessageReceiverGateway) {
        this.SIPMessageReceiverGateway = SIPMessageReceiverGateway;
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
        else {
            callType = (Integer) startCallMessage.get(Keys.CALL_DASH_TYPE);
        }
        Object callUser = startCallMessage.get(Keys.MY_USER_OBJECT);
        if (callUser instanceof HashMap) {
            HashMap<String, Object> callUserHashMap = (HashMap<String, Object>) callUser;
            String uid = (String) callUserHashMap.get(Keys.UID);
            String email = (String) callUserHashMap.get(Keys.EMAIL);
            String username = (String) callUserHashMap.get(Keys.USERNAME);
            CallUser otherUser = new CallUser(uid, username, email);
            CallManager.getInstance();
            CallManager.getInstance().setOtherCallUser(otherUser);
        }
        SIPMessageReceiverGateway.onStartCallMessageReceived(otherUserId, callType);
    }

    @Override
    public void otherUserReadyMessageReceived(HashMap<String, Object> otherUserReadyMessage) {
        SIPMessageReceiverGateway.onOtherUserReadyMessageReceived();
    }

    @Override
    public void hangupMessageReceived(HashMap<String, Object> hangupMessageReceived) {
        SIPMessageReceiverGateway.onHangupMessageReceived();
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

        SIPMessageReceiverGateway.onAcceptCallMessageReceived();
    }

    @Override
    public void declineCallMessageReceived(HashMap<String, Object> declineCallMessage) {
        SIPMessageReceiverGateway.onDeclineCallMessageReceived();
    }

    @Override
    public void disconnectWithErrorMessageReceived(HashMap<String, Object> declineCallMessage) {
        SIPMessageReceiverGateway.onDisconnectWithErrorMessageReceived();
    }

    @Override
    public void callCancelled(HashMap<String, Object> cancelCallMessage) {
        SIPMessageReceiverGateway.onCancelCallMessageReceived();
    }

    @Override
    public void requestToSwitchToVideoCallReceived(HashMap<String, Object> requestForVideoCallMessage) {
        SIPMessageReceiverGateway.onRequestToSwitchToVideoCallMessageReceived();
    }

    @Override
    public void requestToVideoCallDenied(HashMap<String, Object> requestForVideoCallDeniedMessage) {
        SIPMessageReceiverGateway.onRequestToSwitchToVideoCallDenied();
    }

    @Override
    public void requestToVideoCallCancelled(HashMap<String, Object> requestForVideoCallCancelled) {
        SIPMessageReceiverGateway.onRequestToSwitchToVideoCallCancelled();
    }

    @Override
    public void declineCallUserBusyMessageReceived(HashMap<String, Object> declineCallBusyMessage) {
        SIPMessageReceiverGateway.onDeclineCallUserBusyMessageReceived();
    }

    @Override
    public void reportOtherUserOnlineReceived(HashMap<String, Object> reportOtherUserOnlineMessage) {
        SIPMessageReceiverGateway.onReportOtherUserOnlineMessageReceived(reportOtherUserOnlineMessage);
    }
}
