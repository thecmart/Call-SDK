package com.callsdk.ui;

import static com.callsdk.ui.VideoCallFragment.TAG;

import android.content.Context;
import android.util.Log;

import org.webrtc.EglBase;
import org.webrtc.SessionDescription;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;

import io.reactivex.Observable;
import io.reactivex.subjects.PublishSubject;

public class CallManager implements SIPMessageReceiverGatewayInterface, WebRTCMessageReceiverGatewayInterface {

    public CallDelegate callDelegate;
    private static CallManager instance;
    private static String otherUserId;
    public EglBase rootEglBase;
    private SurfaceViewWrapper localVideoView;
    private SurfaceViewWrapper remoteVideoView;
    // Only the video call works right now, so the call type variable is not accessed.
    private Integer callType;
    protected PublishSubject<String> publishSubject = PublishSubject.create();
    protected PublishSubject<String> publishSubjectDisconnectWithErrorMessage = PublishSubject.create();
    // I don't know if I need to hold these two variables in the Call Manager or not. See line 83.
    private SIPMessageReceiverGateway sipMessageReceiverGateway;
    private WebRTCMessageReceiverGateway webRTCMessageReceiverGateway;
    private SIPMessageSenderGateway sipMessageSenderGateway;
    private WebRTCMessageSenderGateway webRTCMessageSenderGateway;
    private WeakReference<ConnectActivity> connectActivityWeakReference;
    private WebRTC webRTC;

    // This Call Manager is a singleton.
    public static CallManager getInstance() {
        if (instance == null) {
            instance = new CallManager();
        }
        return instance;
    }

    // The Call Manager is started when the Connect Activity starts. The firebase signalling has to
    // be start immediately so the app can listen for messages.
    public CallManager() {
        webRTC = new WebRTC();
        setFirebaseSignaling();
    }

    // This is triggered from the ConnectActivity.
    public void initiateCall(String otherUserId, CallDelegate callDelegate, Context context, Boolean initiator, Integer callType) {
        this.otherUserId = otherUserId;
        this.callDelegate = callDelegate;
        localVideoView = callDelegate.getLocalVideoView();
        remoteVideoView = callDelegate.getRemoteVideoView();
        createConnection(localVideoView, remoteVideoView, context, initiator);
    }

    public void createConnection(SurfaceViewWrapper localVideoView, SurfaceViewWrapper remoteVideoView, Context context, Boolean initiator) {
        webRTC.createConnection(localVideoView, remoteVideoView, context, initiator);
    }

    // The Connect Activiy has to talk to the Call Manager in order to start calls.
    public void setConnectActivityWeakReferece(ConnectActivity connectActivity) {
        this.connectActivityWeakReference = new WeakReference<> (connectActivity);
    }

    // See my description on the firebase signaling.
    private void setFirebaseSignaling() {
        // I don't know if I need to hold these two variables in the Call Manager or not.
        this.sipMessageReceiverGateway = new SIPMessageReceiverGateway(this);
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

    public EglBase getRootEglBase() {
        return webRTC.getRootEglBase();
    }

    // This is triggered from the Connect Activity when the user wants to start a call.
    public void sendMessageToStartCall() {
        sipMessageSenderGateway.sendMessageToStartCall();
    }

    // SIP Message Receiver Gateway Interface Methods:

    @Override
    public void onStartCallMessageReceived(String otherUserId) {
        connectActivityWeakReference.get().startCallAsReceiver(otherUserId);
    }

    @Override
    public void onOtherUserReadyMessageReceived() {
        if (connectActivityWeakReference != null) {
            connectActivityWeakReference.get().onOtherUserReadyMessageReceived();
        }
    }

    @Override
    public void onHangupMessageReceived() {
        Log.d(TAG, "Remote hangup triggered");
        remoteHangup();
    }

    // END OF SIP Message Receiver Gateway Interface Methods

    // WebRTC Message Receiver Gateway Interface Methods

    @Override
    public void onIceCandidateReceived(HashMap<String, Object> currentIceCandidate) {
        webRTC.iceCandidateReceived(currentIceCandidate);
    }

    @Override
    public void onOfferSDPReceived(String sdp) {
        webRTC.offerReceived(sdp);
    }

    @Override
    public void onAnswerSDPReceived(String sdp) {
        webRTC.answerReceived(sdp);
    }

    public void sendIceCandidates(Map<String, Object> ice) {
        webRTCMessageSenderGateway.sendIceCandidates(ice);
    }

    public void sendOfferSDP(SessionDescription sdp) {
        webRTCMessageSenderGateway.sendOffer(sdp);
    }

    public void sendAnswerSDP(SessionDescription sdp) {
        webRTCMessageSenderGateway.sendAnswer(sdp);
    }

    public void notifyOtherUserReady() {
        sipMessageSenderGateway.notifyOtherUserReady();
    }

    public void hangup() {
        sipMessageSenderGateway.hangup();
    }

    // END of WebRTC Message Receiver Gateway Interface Methods

    // Triggered if the other caller ends the call.
    public void remoteHangup() {
        webRTC.remoteHangup();
        callDelegate.endCall(Keys.REMOTE_HANGUP);
        // Must remove the active call here once that is set up.
    }

    // Triggered if you end the call.
    public void localHangup() {
        webRTC.localHangup();
        callDelegate.endCall(Keys.LOCAL_HANGUP);
        // Must remove the active call here once that is set up.
    }

    public void switchCamera() {
        webRTC.switchCamera();
    }

    public void toggleAudioMute(Boolean enabled) {
        webRTC.toggleAudioMute(enabled);
    }

    public void logErrorMessage(String message) {
        Log.d("ERROR", message);
        publishSubject.onNext("ERROR: " + message);
    }

    // This sends messages to the CallActivity
    public Observable<String> getPublishSubject() { return publishSubject.hide();
    }

    // This sends error messages that cause a disconnect to the CallActivity
    public Observable<String> getPublishSubjectDisconnectWithErrorMessage() {
        return publishSubjectDisconnectWithErrorMessage.hide();
    }

    // This is triggered if there is an error in the startup process and the call has to be aborted.
    public void finish() {
        callDelegate.endCall(Keys.LOCAL_HANGUP);
    }
}