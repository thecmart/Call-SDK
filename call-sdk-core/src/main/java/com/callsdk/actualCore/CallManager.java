package com.callsdk.actualCore;

import static com.callsdk.actualCore.Keys.TAG;

import android.content.Context;
import android.util.Log;

import com.callsdk.FirebaseMessagingSenderPack.FirebaseMessageSenderInterface;
import com.callsdk.NotificationPack.CallNotificationHandlerInterface;
import com.callsdk.SIPMessagingPack.SIPMessageReceiverGatewayInterface;
import com.callsdk.SIPMessagingPack.SIPMessageReceiverGatewayListener;
import com.callsdk.SIPMessagingPack.SIPMessageSenderGatewayInterface;
import com.callsdk.WebRTCMessagingPack.WebRTCMessageReceiverGatewayInterface;
import com.callsdk.WebRTCMessagingPack.WebRTCMessageReceiverGatewayListener;
import com.callsdk.WebRTCMessagingPack.WebRTCMessageSenderGatewayInterface;
import com.callsdk.WebRTCPack.WebRTC;
import com.callsdk.actualUI.SurfaceViewWrapper;
import com.callsdk.call_sdk_core.R;
import com.callsdk.queryInterface.QueryInterface;

import org.webrtc.EglBase;
import org.webrtc.SessionDescription;

import java.util.HashMap;
import java.util.Map;

public class CallManager implements SIPMessageReceiverGatewayListener, WebRTCMessageReceiverGatewayListener {

    public CallDelegate callDelegate;
    private static final CallManager instance = new CallManager();
    private static String otherUserId;
    private static CallUser otherCallUser;
    private static CallUser myCallUserObject;
    private SurfaceViewWrapper localVideoView;
    private SurfaceViewWrapper remoteVideoView;
    // These two variables are used to receive messages from Firebase. I don't know why they are listed as being unused here.
    protected SIPMessageReceiverGatewayInterface sipMessageReceiver;
    protected WebRTCMessageReceiverGatewayInterface webRTCMessageReceiver;
    protected SIPMessageSenderGatewayInterface sipMessageSender;
    protected WebRTCMessageSenderGatewayInterface webRTCMessageSender;
    private WebRTC webRTC;
    private ActivityMessageInterface activityMessenger;
    protected FirebaseMessageSenderInterface firebaseMessageSenderInterface;
    protected CallNotificationHandlerInterface callNotificationHandlerInterface;
    public static CallSetupData callSetupData = new CallSetupData();

    protected QueryInterface queryInterface;

    // This Call Manager is a singleton.
    public static CallManager getInstance() {
        return instance;
    }

    public static CallSetupData getCallSetupData() {
        return callSetupData;
    }

    public void setFirebaseMessageSenderInterface(FirebaseMessageSenderInterface firebaseMessageSenderInterface) {
        this.firebaseMessageSenderInterface = firebaseMessageSenderInterface;
    }

    public FirebaseMessageSenderInterface getFirebaseMessageSenderInterface () {
        return firebaseMessageSenderInterface;
    }

    public void setSIPMessageReceiverGateway(SIPMessageReceiverGatewayInterface gateway) {
        sipMessageReceiver = gateway;
        gateway.setMessageReceiverGatewayListener(this);
    }

    public void setSIPMessageSenderGatewayInterface(SIPMessageSenderGatewayInterface gateway) {
        sipMessageSender = gateway;
    }

    public void setWebRTCMessageReceiverGateway(WebRTCMessageReceiverGatewayInterface gateway) {
        webRTCMessageReceiver = gateway;
        gateway.setMessageReceiverGatewayListener(this);
    }

    public void setWebRTCMessageSenderGatewayInterface(WebRTCMessageSenderGatewayInterface gateway) {
        webRTCMessageSender = gateway;
    }

    public void setCallNotificationInterface(CallNotificationHandlerInterface callNotificationHandlerInterface) {
        this.callNotificationHandlerInterface = callNotificationHandlerInterface;
    }

    public CallNotificationHandlerInterface getCallNotificationHandlerInterface() {
        return callNotificationHandlerInterface;
    }

    public QueryInterface getQueryInterface() {
        return queryInterface;
    }

    public void setQueryInterface(QueryInterface queryInterface) {
        this.queryInterface = queryInterface;
    }

    // The Call Manager is started when the Connect Activity starts. The firebase signalling has to
    // be start immediately so the app can listen for messages.
    public CallManager() {
        webRTC = new WebRTC();
        setFirebaseSignaling();
    }

    // This method is called by every activity that is launched so that messages from the CallManager can send messages to said activity.
    public void setCurrentActivity(ActivityMessageInterface activityMessenger) {
        this.activityMessenger = activityMessenger;
    }

    // This is triggered from the CallModel.
    public void initiateCall(String otherUserId, Boolean initiator, Integer callType, SurfaceViewWrapper largeSurfaceViewWrapper, SurfaceViewWrapper smallSurfaceViewWrapper, Context context) {
        webRTC.clear();
        this.otherUserId = otherUserId;
        // Call type 1 is a video call. Call type 2 is an audio call. For the video call we need to add the views to the createConnection method.
        if (callType == 1) {
            createConnection(largeSurfaceViewWrapper, smallSurfaceViewWrapper, context, initiator, callType);
        }
        else {
            createConnection(null, null, context, initiator, callType);
        }
    }

    public void setMyCallUserObject(CallUser callUser) {
        myCallUserObject = callUser;
    }

    public CallUser getMyCallUserObject() {
        return myCallUserObject;
    }

    // This connects the Video and Audio call fragment to the CallManager.
    public void setCallDelegate(CallDelegate callDelegate) {
        this.callDelegate = callDelegate;
    }

    // The actual process of setting up the call is left to the WebRTC class.
    public void createConnection(SurfaceViewWrapper localVideoView, SurfaceViewWrapper remoteVideoView, Context context, Boolean initiator, Integer callType) {
        webRTC.createConnection(localVideoView, remoteVideoView, context, initiator, callType);
    }

    // See my description on the firebase signaling.
    private void setFirebaseSignaling() {
    }

    // Presently there is only one other user and the ID of him is stored here.
    public static void setOtherUserId(String otherUserId) {
        CallManager.otherUserId = otherUserId;
    }

    public String getOtherUserId() {
        return otherUserId;
    }

    public static void setOtherCallUser(CallUser callUser) {
        CallManager.otherCallUser = callUser;
    }

    public CallUser getOtherCallUser() {
        return otherCallUser;
    }

    // IDK what this is but the views in the VideoCallFragment need it to be initialised.
    public EglBase getRootEglBase() {
        return webRTC.getRootEglBase();
    }

    // SIP Message Receiver Gateway Interface Methods:
    // These are the messages that are sent from one phone to the other.

    // This is triggered from the Connect Activity when the user wants to start a call.
    public void sendMessageToStartCall(Integer callType) {
        sipMessageSender.sendMessageToStartCall(callType);
    }

    public void acceptCall() {
        sipMessageSender.acceptCall();
    }

    public void declineCall() {
        sipMessageSender.declineCall();
    }

    public void sendRequestToSwitchToVideoCall() {
        sipMessageSender.sendRequestToSwitchToVideoCall();
    }

    public void videoCallRequestDeclined() {
        sipMessageSender.videoCallRequestDeclined();
    }

    public void cancelRequestForVideoCall() {
        sipMessageSender.cancelRequestForVideoCall();
    }

    public void notifyOtherUserReady() {
        sipMessageSender.notifyOtherUserReady();
    }

    public void hangup() {
        sipMessageSender.hangup();
    }

    public void cancelCall() {
        sipMessageSender.cancelCall();
    }

    // END OF SIP Message Receiver Gateway Interface Methods.

    // Messages to Activity:

    @Override
    public void onStartCallMessageReceived(String otherUserId, Integer callType) {
        Map<String, Object> map = new HashMap<>();
        map.put(Keys.OTHER_USER, otherUserId);
        map.put(Keys.CALL_TYPE, callType);
        setOtherUserId(otherUserId);
        activityMessenger.messageFromCallManager(InternalMessageType.Start_Call, map);
    }

    @Override
    public void onOtherUserReadyMessageReceived() {
        activityMessenger.messageFromCallManager(InternalMessageType.Other_User_Ready, null);
    }

    @Override
    public void onHangupMessageReceived() {
        // "Remote hangup triggered"
        Log.d(TAG, Config.getContext().getString(R.string.remote_hangup_triggered));
        remoteHangupTriggered();
    }

    @Override
    public void onAcceptCallMessageReceived() {
        activityMessenger.messageFromCallManager(InternalMessageType.Call_Accepted, null);
    }

    @Override
    public void onDeclineCallMessageReceived() {
        activityMessenger.messageFromCallManager(InternalMessageType.Call_Declined, null);
    }

    @Override
    public void onRequestToSwitchToVideoCallMessageReceived() {
        activityMessenger.messageFromCallManager(InternalMessageType.Request_To_Switch_To_Video_Call, null);
    }

    @Override
    public void onRequestToSwitchToVideoCallDenied() {
        activityMessenger.messageFromCallManager(InternalMessageType.Request_To_Video_Call_Denied, null);
    }

    @Override
    public void onRequestToSwitchToVideoCallCancelled() {
        activityMessenger.messageFromCallManager(InternalMessageType.Request_To_Video_Call_Cancelled, null);
    }

    // END Messages to Activity.

    // Call Ending methods.

    @Override
    public void onDisconnectWithErrorMessageReceived() {
        webRTC.remoteHangup();
        activityMessenger.messageFromCallManager(InternalMessageType.Disconnect_With_Remote_Error, null);
    }

    @Override
    public void onCancelCallMessageReceived() {
        if (webRTC != null) {
            webRTC.remoteHangup();
        }
        activityMessenger.messageFromCallManager(InternalMessageType.Call_Cancelled, null);
    }

    // END Call Ending methods.

    // WebRTC Message Receiver Gateway Interface Methods

    public void sendIceCandidates(Map<String, Object> ice) {
        webRTCMessageSender.sendIceCandidates(ice);
    }

    public void sendOfferSDP(SessionDescription sdp) {
        webRTCMessageSender.sendOffer(sdp);
    }

    public void sendAnswerSDP(SessionDescription sdp) {
        webRTCMessageSender.sendAnswer(sdp);
    }

    // END of WebRTC Message Receiver Gateway Interface Methods

    // Triggered if the other caller ends the call.
    public void remoteHangupTriggered() {
        webRTC.remoteHangup();
        activityMessenger.messageFromCallManager(InternalMessageType.Remote_Hangup, null);
    }

    // Triggered if you end the call.
    public void localHangupTriggered() {
        webRTC.localHangup();
        activityMessenger.messageFromCallManager(InternalMessageType.Local_Hangup, null);
    }

    // This is a transfer of the ICE candidates from the firebase messaging class to the WebRTC class.
    @Override
    public void onIceCandidateReceived(HashMap<String, Object> currentIceCandidate) {
        webRTC.iceCandidateReceived(currentIceCandidate);
    }

    // The SDP is the session description protocol. These have to be exchanged before the call can happen.
    @Override
    public void onOfferSDPReceived(String sdp) {
        webRTC.offerReceived(sdp);
    }

    @Override
    public void onAnswerSDPReceived(String sdp) {
        webRTC.answerReceived(sdp);
    }

    public void switchCamera() {
        webRTC.switchCamera();
    }

    public void toggleAudioMute(Boolean enabled) {
        webRTC.toggleAudioMute(enabled);
    }

    // This method is not currently used but was created in case the other phone has a critical error that forces it to crash.
    public void disconnectWithOtherPhoneErrorMessage(String message) {
        Log.d(Keys.ERROR, message);
        Map<String, Object> map = new HashMap<>();
        map.put(Keys.ERROR_MESSAGE, map);
        activityMessenger.messageFromCallManager(InternalMessageType.Disconnect_With_Remote_Error, map);
    }

    // This is triggered if there is an error in the startup process and the call has to be aborted.
    public void disconnectWithError() {
        sipMessageSender.disconnectWithError();
        activityMessenger.messageFromCallManager(InternalMessageType.Disconnect_With_Local_Error, null);
    }

    public void sendMessageToActivity(String message) {
        Map<String, Object> map = null;
        map.put("message", message);
        activityMessenger.messageFromCallManager(InternalMessageType.Display_Toast, map);
    }
}