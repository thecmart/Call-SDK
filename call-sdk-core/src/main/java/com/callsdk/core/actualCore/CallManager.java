package com.callsdk.core.actualCore;

import static com.callsdk.core.actualCore.Keys.TAG;

import android.content.Context;
import android.os.CountDownTimer;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleObserver;
import androidx.lifecycle.OnLifecycleEvent;
import androidx.lifecycle.ProcessLifecycleOwner;

import com.callsdk.core.FirebaseAuthenticationPack.FirebaseAuthentication;
import com.callsdk.core.FirebaseMessagingSenderPack.FirebaseMessageSender;
import com.callsdk.core.NotificationPack.CallNotificationHandler;
import com.callsdk.core.NotificationPack.FirebaseTokenProcessor;
import com.callsdk.core.SIPMessagingPack.SIPMessageReceiver;
import com.callsdk.core.SIPMessagingPack.SIPMessageReceiverGateway;
import com.callsdk.core.SIPMessagingPack.SIPMessageSenderGateway;
import com.callsdk.core.WebRTCMessagingPack.WebRTCMessageReceiver;
import com.callsdk.core.WebRTCMessagingPack.WebRTCMessageReceiverGateway;
import com.callsdk.core.WebRTCMessagingPack.WebRTCMessageSenderGateway;
import com.callsdk.core.WebRTCPack.WebRTC;
import com.callsdk.core.actualCore.FirebaseMessageReceiverPack.FirebaseMessageReceiver;
import com.callsdk.core.actualUI.SurfaceViewWrapper;
import com.callsdk.core.R;
import com.callsdk.core.queryInterface.Query;
import com.firebase.ui.auth.AuthUI;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.webrtc.EglBase;
import org.webrtc.SessionDescription;

import java.util.HashMap;
import java.util.Map;

public class CallManager implements SIPMessageReceiverGateway, WebRTCMessageReceiverGateway, LifecycleObserver {

    protected CallDelegate callDelegate;
    private static final CallManager instance = new CallManager();
    private CallUser otherCallUser;
    private CallUser myCallUserObject;
    protected SIPMessageReceiver sipMessageReceiver;
    protected WebRTCMessageReceiver webRTCMessageReceiver;
    protected SIPMessageSenderGateway sipMessageSender;
    protected WebRTCMessageSenderGateway webRTCMessageSender;
    private WebRTC webRTC;
    private ActivityMessageReceiver activityMessenger;
    protected FirebaseMessageSender firebaseMessageSender;
    protected FirebaseMessageReceiver firebaseMessageReceiver;
    protected CallNotificationHandler callNotificationHandler;
    protected Query query;
    protected FirebaseAuthentication firebaseAuthentication;
    protected FirebaseTokenProcessor firebaseTokenProcessor;
    protected Map<String, Object> pendingActivityMessage = null;
    protected Boolean currentlyOnCall = false;
    protected Boolean appIsInForeground = false;
    protected CountDownTimer onlineReportTimer;
    protected CountDownTimer callTimeoutTimer;

    public Boolean getCurrentlyOnCall() {
        return currentlyOnCall;
    }

    public void setCurrentlyOnCall(Boolean currentlyOnCall) {
        this.currentlyOnCall = currentlyOnCall;
        if (currentlyOnCall) {
            runOnlineReportingAndChecking();
        } else {
            if (onlineReportTimer != null) {
                onlineReportTimer.cancel();
            }
            if (callTimeoutTimer != null) {
                callTimeoutTimer.cancel();
            }
        }
    }

    public FirebaseTokenProcessor getFirebaseTokenProcessor() {
        return firebaseTokenProcessor;
    }

    public void setFirebaseTokenProcessor(FirebaseTokenProcessor firebaseTokenProcessor) {
        this.firebaseTokenProcessor = firebaseTokenProcessor;
    }

    public void updateToken() {
        firebaseTokenProcessor.updateToken();
    }

    // If a call is currently active, this method will report to the other user that it is online continuously until the call ends.
    private void runOnlineReportingAndChecking() {
        onlineReportTimer = new CountDownTimer(Config.getOnlineReportInterval(), 500) {
            @Override
            public void onTick(long millisUntilFinished) {

            }

            @Override
            public void onFinish() {
                if (currentlyOnCall) {
                    reportBeingOnline();
                    onlineReportTimer.start();
                }
            }
        };

        onlineReportTimer.start();

        // If during the call the app gets no response from the other user, it will assume that user if offline after a ser amount of time.
        callTimeoutTimer = new CountDownTimer(Config.getOnlineCheckTimeoutTime(), 500) {
            @Override
            public void onTick(long millisUntilFinished) {

            }

            @Override
            public void onFinish() {
                activityMessenger.messageFromCallManager(InternalMessage.Connection_Failure, null);
                callTimeoutTimer.cancel();
                hangup();
            }
        };

        callTimeoutTimer.start();
    }

    // This Call Manager is a singleton.
    public static CallManager getInstance() {
        return instance;
    }

    public void setFirebaseMessageSenderInterface(FirebaseMessageSender firebaseMessageSender) {
        this.firebaseMessageSender = firebaseMessageSender;
    }

    public void setFirebaseMessageReceiverInterface(FirebaseMessageReceiver firebaseMessageReceiver) {
        this.firebaseMessageReceiver = firebaseMessageReceiver;
    }

    public FirebaseMessageSender getFirebaseMessageSenderInterface () {
        return firebaseMessageSender;
    }

    public void setSIPMessageReceiverGateway(SIPMessageReceiver gateway) {
        sipMessageReceiver = gateway;
        gateway.setMessageReceiverGatewayListener(this);
    }

    public void setSIPMessageSenderGatewayInterface(SIPMessageSenderGateway gateway) {
        sipMessageSender = gateway;
    }

    public void setWebRTCMessageReceiverGateway(WebRTCMessageReceiver gateway) {
        webRTCMessageReceiver = gateway;
        gateway.setMessageReceiverGatewayListener(this);
    }

    public void setWebRTCMessageSenderGatewayInterface(WebRTCMessageSenderGateway gateway) {
        webRTCMessageSender = gateway;
    }

    public void setCallNotificationInterface(CallNotificationHandler callNotificationHandler) {
        this.callNotificationHandler = callNotificationHandler;
    }

    public CallNotificationHandler getCallNotificationHandlerInterface() {
        return callNotificationHandler;
    }

    public Query getQueryInterface() {
        return query;
    }

    public void setQueryInterface(Query query) {
        this.query = query;
    }

    public void setFirebaseAuthenticator(FirebaseAuthentication firebaseAuthentication) {
        this.firebaseAuthentication = firebaseAuthentication;
        firebaseAuthentication.setFirebaseAuthStateListener();
    }

    // The Call Manager is started when the Connect Activity starts. The firebase signalling has to
    // be start immediately so the app can listen for messages.
    public CallManager() {
        webRTC = new WebRTC();
        ProcessLifecycleOwner.get().getLifecycle().addObserver(this);
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_STOP)
    public void onAppBackgrounded() {
        Log.i(TAG, "APP IS IN BACKGROUND");
        appIsInForeground = false;
    }

    // If the app switches from background to foreground, the app must pull the last message it has received.
    @OnLifecycleEvent(Lifecycle.Event.ON_START)
    public void onAppForegrounded() {
        Log.i(TAG, "APP IS IN FOREGROUND");
        appIsInForeground = true;
        if (pendingActivityMessage != null && appIsInForeground && activityMessenger != null) {
            InternalMessage internalMessage = (InternalMessage) pendingActivityMessage.get("InternalMessage");
            activityMessenger.messageFromCallManager(internalMessage, pendingActivityMessage);
            pendingActivityMessage = null;
        };
    }

    // This method is called by every activity that is launched so that messages from the CallManager can send messages to said activity.
    public void setCurrentActivity(ActivityMessageReceiver activityMessenger) {
        // If message is waiting, send that one.
        this.activityMessenger = activityMessenger;
        // If a message to start a call came in before the activity was launched, now is the time to send the activity that message.
        if (pendingActivityMessage != null && appIsInForeground) {
            InternalMessage internalMessage = (InternalMessage) pendingActivityMessage.get("InternalMessage");
            activityMessenger.messageFromCallManager(internalMessage, pendingActivityMessage);
            pendingActivityMessage = null;
        }
    }

    // This is triggered from the CallModel.
    public void initiateCall(String otherUserId, Boolean initiator, Integer callType, Context context, CallDelegate callDelegate) {
        webRTC.clear();
        // Call type 1 is a video call. Call type 2 is an audio call. For the video call we need to add the views to the createConnection method.
        if (callType == 1) {
            SurfaceViewWrapper largeSurfaceViewWrapper = callDelegate.getSmallVideoView();
            SurfaceViewWrapper smallSurfaceViewWrapper = callDelegate.getLargeVideoView();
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

    public void onAuthStateChanged(FirebaseUser currentUser) {
        if (currentUser != null) {
            writeUserDataToFirebase(currentUser);
            getThisUserCallUserObject(currentUser);
            // If the app is started via the notification, the activityMessenger will be null.
            if (activityMessenger != null) {
                activityMessenger.messageFromCallManager(InternalMessage.Login, null);
            }
        } else {
            if (activityMessenger != null) {
                activityMessenger.messageFromCallManager(InternalMessage.Logout, null);
            }
        }
    }

    public void signOut(Context context) {
        // [START auth_fui_signout]
        AuthUI.getInstance().signOut(context);
        // [END auth_fui_signout]
    }

    // You can add a response to the error if you want.
    private void writeUserDataToFirebase(FirebaseUser currentUser) {
        if(currentUser.getEmail() != null) {
            firebaseMessageSender.setEmailInFirebase(currentUser.getEmail());
        } else {
            // TODO: Send Error Message to activity if needed.
            // Toast.makeText(this, getString(R.string.email_is_null), Toast.LENGTH_LONG).show();
        }

        if(currentUser.getUid() != null) {
            firebaseMessageSender.setUidInFirebase(currentUser.getUid());
        } else {
            // TODO: Send Error Message to activity if needed.
            // Toast.makeText(this, getString(R.string.email_is_null), Toast.LENGTH_LONG).show();
        }
    }

    // You can add a response to the error if you want.
    protected void getThisUserCallUserObject(FirebaseUser currentUser) {
        String thisUserUid = currentUser.getUid();
        if (thisUserUid != null) {
            FirebaseDatabase.getInstance().getReference().child(Keys.FIRESTREAM_PROD_USERS).child(thisUserUid).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    CallUser callUser = dataSnapshot.getValue(CallUser.class);
                    CallManager.getInstance().setMyCallUserObject(callUser);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    // Send Error Message to activity if needed.
                }
            });
        }
        else {
            // Here you can respond to the event that the current user is null if you want.
        }
    }

    public void setOtherCallUser(CallUser callUser) {
        this.otherCallUser = callUser;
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
        setCurrentlyOnCall(true);
    }

    public void reportBeingOnline() {
        sipMessageSender.reportBeingOnline();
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
    public void onStartCallMessageReceived(Integer callType) {
        if (currentlyOnCall) {
            String otherUserId = CallManager.getInstance().getOtherCallUser().getUid();
            sipMessageSender.declineCallBecauseBusy(otherUserId);
            // send message that you are currently lon call.
            return;
        }
        Map<String, Object> map = new HashMap<>();
        map.put(Keys.OTHER_USER, getOtherCallUser().getUid());
        map.put(Keys.CALL_TYPE, callType);
        if (activityMessenger != null && appIsInForeground) {
            activityMessenger.messageFromCallManager(InternalMessage.Start_Call, map);
        }
        else {
            map.put("InternalMessage", InternalMessage.Start_Call);
            pendingActivityMessage = map;
        }

    }

    @Override
    public void onOtherUserReadyMessageReceived() {
        activityMessenger.messageFromCallManager(InternalMessage.Other_User_Ready, null);
    }

    @Override
    public void onHangupMessageReceived() {
        Log.d(TAG, Config.getContext().getString(R.string.remote_hangup_triggered));
        remoteHangupTriggered();
    }

    @Override
    public void onAcceptCallMessageReceived() {
        activityMessenger.messageFromCallManager(InternalMessage.Call_Accepted, null);
    }

    @Override
    public void onDeclineCallMessageReceived() {
        activityMessenger.messageFromCallManager(InternalMessage.Call_Declined, null);
    }

    @Override
    public void onRequestToSwitchToVideoCallMessageReceived() {
        activityMessenger.messageFromCallManager(InternalMessage.Request_To_Switch_To_Video_Call, null);
    }

    @Override
    public void onRequestToSwitchToVideoCallDenied() {
        activityMessenger.messageFromCallManager(InternalMessage.Request_To_Video_Call_Denied, null);
    }

    @Override
    public void onRequestToSwitchToVideoCallCancelled() {
        activityMessenger.messageFromCallManager(InternalMessage.Request_To_Video_Call_Cancelled, null);
    }

    @Override
    public void onDeclineCallUserBusyMessageReceived() {
        activityMessenger.messageFromCallManager(InternalMessage.Call_Declined_User_Busy, null);
    }

    @Override
    public void onReportOtherUserOnlineMessageReceived(HashMap<String, Object> reportOtherUserOnlineMessage) {
        String otherUserId = (String) reportOtherUserOnlineMessage.get(Keys.MY_USER_ID_KEY);
        if (otherUserId != null && CallManager.getInstance().otherCallUser != null && callTimeoutTimer != null) {
            if (otherUserId.equals(CallManager.getInstance().getOtherCallUser().getUid())) {
                callTimeoutTimer.cancel();
                callTimeoutTimer.start();
            }
        }
    }

    // END Messages to Activity.

    // Call Ending methods.

    @Override
    public void onDisconnectWithErrorMessageReceived() {
        webRTC.remoteHangup();
        activityMessenger.messageFromCallManager(InternalMessage.Disconnect_With_Remote_Error, null);
    }

    @Override
    public void onCancelCallMessageReceived() {
        if (webRTC != null) {
            webRTC.remoteHangup();
        }
        if(activityMessenger != null) {
            activityMessenger.messageFromCallManager(InternalMessage.Call_Cancelled, null);
        }
        else {
            Map<String, Object> map = new HashMap<>();
            map.put("InternalMessage", InternalMessage.Call_Cancelled);
            pendingActivityMessage = map;
        }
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
        activityMessenger.messageFromCallManager(InternalMessage.Remote_Hangup, null);
    }

    // Triggered if you end the call.
    public void localHangupTriggered() {
        webRTC.localHangup();
        hangup();
        activityMessenger.messageFromCallManager(InternalMessage.Local_Hangup, null);
    }

    // This is a transfer of the ICE candidates from the firebase messaging class to the WebRTC class.
    @Override
    public void onIceCandidateReceived(HashMap<String, Object> currentIceCandidate) {
        webRTC.iceCandidateReceived(currentIceCandidate);
    }

    // The SDP is the session description protocol. These have to be exchanged before the call can happen.
    @Override
    public void onOfferSDPReceived(String sdp) {
        if (sdp != null) {
            webRTC.offerReceived(sdp);
        }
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
        activityMessenger.messageFromCallManager(InternalMessage.Disconnect_With_Remote_Error, map);
    }

    // This is triggered if there is an error in the startup process and the call has to be aborted.
    public void disconnectWithError() {
        sipMessageSender.disconnectWithError();
        activityMessenger.messageFromCallManager(InternalMessage.Disconnect_With_Local_Error, null);
    }

    public void sendMessageToActivity(String message) {
        Map<String, Object> map = new HashMap<>();
        if (message != null) {
            map.put("message", message);
            activityMessenger.messageFromCallManager(InternalMessage.Display_Toast, map);
        }
    }

    public void startRingingAfterSendingNotification(String callType) {
        Map<String, Object> map = new HashMap<>();
        map.put(Keys.OTHER_USER, getOtherCallUser().getUid());
        map.put(Keys.CALL_TYPE, callType);
        activityMessenger.messageFromCallManager(InternalMessage.Start_Ringing_After_Sending_Notification, map);
    }
}