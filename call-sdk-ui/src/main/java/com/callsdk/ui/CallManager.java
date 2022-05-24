package com.callsdk.ui;

import static com.callsdk.ui.VideoCallFragment.TAG;

import android.content.Context;
import android.util.Log;

import com.callsdk.ui.FirebaseQuearyPack.CallUser;

import org.webrtc.EglBase;
import org.webrtc.SessionDescription;

import java.util.HashMap;
import java.util.Map;

public class CallManager implements MessageReceiverGatewayListener, WebRTCMessageReceiverGatewayInterface {

    public CallDelegate callDelegate;
    private static final CallManager instance = new CallManager();
    private static String otherUserId;
    private static CallUser otherCallUser;
    private static CallUser myCallUserObject;
    private SurfaceViewWrapper localVideoView;
    private SurfaceViewWrapper remoteVideoView;
    // These two variables are used to receive messages from Firebase. I don't know why they are listed as being unused here.
    protected MessageReceiverGateway sipMessageReceiverGateway;
    private WebRTCMessageReceiverGateway webRTCMessageReceiverGateway;
    private SIPMessageSenderGateway sipMessageSenderGateway;
    private WebRTCMessageSenderGateway webRTCMessageSenderGateway;
    private WebRTC webRTC;
    private ActivityMessageInterface activityMessageInterface;

    // This Call Manager is a singleton.
    public static CallManager getInstance() {
        return instance;
    }

    public void setMessageReceiverGateway(MessageReceiverGateway gateway) {
        sipMessageReceiverGateway = gateway;
        gateway.setMessageReceiverGatewayListener(this);
    }
    // The Call Manager is started when the Connect Activity starts. The firebase signalling has to
    // be start immediately so the app can listen for messages.
    public CallManager() {
        webRTC = new WebRTC();
        setFirebaseSignaling();
    }

    // This method is called by every activity that is launched so that messages from the CallManager can send messages to said activity.
    public void setCurrentActivity(ActivityMessageInterface activityMessageInterface) {
        this.activityMessageInterface = activityMessageInterface;
    }

    // This is triggered from the CallModel.
    public void initiateCall(String otherUserId, CallDelegate callDelegate, Context context, Boolean initiator, Integer callType) {
        webRTC.clear();
        this.otherUserId = otherUserId;
        this.callDelegate = callDelegate;
        // Call type 1 is a video call. Call type 2 is an audio call. For the video call we need to add the views to the createConnection method.
        if (callType == 1 && callDelegate != null) {
            localVideoView = callDelegate.getLocalVideoView();
            remoteVideoView = callDelegate.getRemoteVideoView();
            createConnection(localVideoView, remoteVideoView, context, initiator, callType);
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
        this.sipMessageReceiverGateway = new SIPMessageReceiverGateway();
        sipMessageReceiverGateway.setMessageReceiverGatewayListener(this);
        this.webRTCMessageReceiverGateway = new WebRTCMessageReceiverGateway(this);
        this.sipMessageSenderGateway = new SIPMessageSenderGateway();
        this.webRTCMessageSenderGateway = new WebRTCMessageSenderGateway();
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
        sipMessageSenderGateway.sendMessageToStartCall(callType);
    }

    public void acceptCall() {
        sipMessageSenderGateway.acceptCall();
    }

    public void declineCall() {
        sipMessageSenderGateway.declineCall();
    }

    public void sendRequestToSwitchToVideoCall() {
        sipMessageSenderGateway.sendRequestToSwitchToVideoCall();
    }

    public void videoCallRequestDeclined() {
        sipMessageSenderGateway.videoCallRequestDeclined();
    }

    public void cancelRequestForVideoCall() {
        sipMessageSenderGateway.cancelRequestForVideoCall();
    }

    public void notifyOtherUserReady() {
        sipMessageSenderGateway.notifyOtherUserReady();
    }

    public void hangup() {
        sipMessageSenderGateway.hangup();
    }

    public void cancelCall() {
        sipMessageSenderGateway.cancelCall();
    }

    // END OF SIP Message Receiver Gateway Interface Methods.

    // Messages to Activity:

    @Override
    public void onStartCallMessageReceived(String otherUserId, Integer callType) {
        Map<String, Object> map = new HashMap<>();
        map.put(Keys.OTHER_USER, otherUserId);
        map.put(Keys.CALL_TYPE, callType);
        setOtherUserId(otherUserId);
        activityMessageInterface.messageFromCallManager(InternalMessageType.Start_Call, map);
    }

    @Override
    public void onOtherUserReadyMessageReceived() {
        activityMessageInterface.messageFromCallManager(InternalMessageType.Other_User_Ready, null);
    }

    @Override
    public void onHangupMessageReceived() {
        Log.d(TAG, "Remote hangup triggered");
        remoteHangupTriggered();
    }

    @Override
    public void onAcceptCallMessageReceived() {
        activityMessageInterface.messageFromCallManager(InternalMessageType.Call_Accepted, null);
    }

    @Override
    public void onDeclineCallMessageReceived() {
        activityMessageInterface.messageFromCallManager(InternalMessageType.Call_Declined, null);
    }

    @Override
    public void onRequestToSwitchToVideoCallMessageReceived() {
        activityMessageInterface.messageFromCallManager(InternalMessageType.Request_To_Switch_To_Video_Call, null);
    }

    @Override
    public void onRequestToSwitchToVideoCallDenied() {
        activityMessageInterface.messageFromCallManager(InternalMessageType.Request_To_Video_Call_Denied, null);
    }

    @Override
    public void onRequestToSwitchToVideoCallCancelled() {
        activityMessageInterface.messageFromCallManager(InternalMessageType.Request_To_Video_Call_Cancelled, null);
    }

    // END Messages to Activity.

    // Call Ending methods.

    @Override
    public void onDisconnectWithErrorMessageReceived() {
        webRTC.remoteHangup();
        activityMessageInterface.messageFromCallManager(InternalMessageType.Disconnect_With_Remote_Error, null);
    }

    @Override
    public void onCancelCallMessageReceived() {
        if (webRTC != null) {
            webRTC.remoteHangup();
        }
        activityMessageInterface.messageFromCallManager(InternalMessageType.Call_Cancelled, null);
    }

    // END Call Ending methods.

    // WebRTC Message Receiver Gateway Interface Methods

    public void sendIceCandidates(Map<String, Object> ice) {
        webRTCMessageSenderGateway.sendIceCandidates(ice);
    }

    public void sendOfferSDP(SessionDescription sdp) {
        webRTCMessageSenderGateway.sendOffer(sdp);
    }

    public void sendAnswerSDP(SessionDescription sdp) {
        webRTCMessageSenderGateway.sendAnswer(sdp);
    }

    // END of WebRTC Message Receiver Gateway Interface Methods

    // Triggered if the other caller ends the call.
    public void remoteHangupTriggered() {
        webRTC.remoteHangup();
        activityMessageInterface.messageFromCallManager(InternalMessageType.Remote_Hangup, null);
    }

    // Triggered if you end the call.
    public void localHangupTriggered() {
        webRTC.localHangup();
        activityMessageInterface.messageFromCallManager(InternalMessageType.Local_Hangup, null);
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
        Log.d("ERROR", message);
        Map<String, Object> map = new HashMap<>();
        map.put(Keys.ERROR_MESSAGE, map);
        activityMessageInterface.messageFromCallManager(InternalMessageType.Disconnect_With_Remote_Error, map);
    }

    // This is triggered if there is an error in the startup process and the call has to be aborted.
    public void disconnectWithError() {
        sipMessageSenderGateway.disconnectWithError();
        activityMessageInterface.messageFromCallManager(InternalMessageType.Disconnect_With_Local_Error, null);
    }
}