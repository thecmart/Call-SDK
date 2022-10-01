package com.callsdk.call_sdk_firebase_messaging;

import android.util.Log;

import com.callsdk.SIPMessagingPack.SIPMessageReceiver;
import com.callsdk.WebRTCMessagingPack.WebRTCMessageReceiver;
import com.callsdk.actualCore.Config;
import com.callsdk.actualCore.Keys;
import com.callsdk.call_sdk_ui.R;
import com.callsdk.ui.VideoCallFragment;

import java.util.HashMap;
import java.util.Map;

import firestream.chat.namespace.Fire;
import io.reactivex.disposables.Disposable;
import sdk.guru.common.RX;

public class FirebaseMessageReceiver {

    public Disposable receiver;
    private WebRTCMessageReceiver webRTCMessageReceiver;
    private SIPMessageReceiver sipMessageReceiver;
    private static FirebaseMessageReceiver instance;

    // We only need one instance of the listener.
    public static FirebaseMessageReceiver getInstance() {
        if (instance == null) {
            instance = new FirebaseMessageReceiver();
        }
        return instance;
    }

    // The listener is created immediately upon the user logging in to firebase.
    public FirebaseMessageReceiver() {
        setReceiver();
    }

    public void setReceiver() {
        if (!receiverExists() || receiver.isDisposed()) {

            receiver = Fire.stream().getSendableEvents().getMessages().pastAndNewEvents().observeOn(RX.main()).subscribe(messageEvent -> {
                if (messageEvent.isAdded()) {
                    Map<String, Object> message = messageEvent.get().getBody().get();
                    Object textObject = message.get(Keys.SIGNALING_TYPE);
                    if (textObject instanceof String) {
                        String signalingType = (String) textObject;
                        Log.d(Keys.MESSAGE_RECEIVED_TAG, signalingType);
                        onMessageReceived((HashMap) message, signalingType);
                    } else {
                        Log.d(Keys.MESSAGE_RECEIVED_TAG, Config.getContext().getString(R.string.no_signaling_type_present));
                    }
                }
            });

            Fire.stream().manage(receiver);
        }
    }

    public boolean receiverExists() {
        if (receiver == null) {
            return false;
        } else {
            return true;
        }
    }

    // Connect the interfaces to the gateways. There is the WebRTC gateway and the SIP message gateway.
    public void connectWebRTCInterfaceEvents(WebRTCMessageReceiver webRTCMessageReceiverInterface) {
        this.webRTCMessageReceiver = webRTCMessageReceiverInterface;
    }

    public void connectSIPInterfaceEvents(SIPMessageReceiver messageReceiverGateway) {
        this.sipMessageReceiver = messageReceiverGateway;
    }


    // Here the message is processed. It is sent to the appropriate gateway.
    public void onMessageReceived (HashMap<String, Object> message, String signalingType) {

        if (signalingType.equals(Keys.ICE) && webRTCMessageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.ice_candidate_received));
            webRTCMessageReceiver.iceCandidateReceived(message);
        }
        else if (signalingType.equals(Keys.OFFER_SDP) && webRTCMessageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.offer_sdp_received));
            webRTCMessageReceiver.offerSDPReceived(message);
        }
        else if (signalingType.equals(Keys.ANSWER_SDP) && webRTCMessageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.answer_sdp_received));
            webRTCMessageReceiver.answerSDPReceived(message);
        }
        else if (signalingType.equals(Keys.ONLINE_REPORT) && sipMessageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.report_online_received));
            sipMessageReceiver.reportOtherUserOnlineReceived(message);
        }
        else if (signalingType.equals(Keys.START_CALL) && sipMessageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.start_call_message_received));
            sipMessageReceiver.startCallFromOtherUserMessageReceived(message);
        }
        else if (signalingType.equals(Keys.NOTIFY_OTHER_USER_READY) && sipMessageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.other_user_ready_message_received));
            sipMessageReceiver.otherUserReadyMessageReceived(message);
        }
        else if (signalingType.equals(Keys.HANGUP) && sipMessageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.remote_hangup));
            sipMessageReceiver.hangupMessageReceived(message);
        }
        else if (signalingType.equals(Keys.ACCEPT_CALL) && sipMessageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.other_user_call_accepted));
            sipMessageReceiver.acceptCallMessageReceived(message);
        }
        else if (signalingType.equals(Keys.DECLINE_CALL) && sipMessageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.other_user_call_declined));
            sipMessageReceiver.declineCallMessageReceived(message);
        }
        else if (signalingType.equals(Keys.DISCONNECT_WITH_ERROR) && sipMessageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.error_other_user_disconnected));
            sipMessageReceiver.disconnectWithErrorMessageReceived(message);
        }
        else if (signalingType.equals(Keys.CALL_CANCELLED) && sipMessageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.other_user_call_cancelled));
            sipMessageReceiver.callCancelled(message);
        }
        else if (signalingType.equals(Keys.REQUEST_SWITCH_TO_VIDEO_CALL) && sipMessageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.request_switch_to_video));
            sipMessageReceiver.requestToSwitchToVideoCallReceived(message);
        }
        else if (signalingType.equals(Keys.REQUEST_VIDEO_CALL_DENIED) && sipMessageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.request_switch_video_denied));
            sipMessageReceiver.requestToVideoCallDenied(message);
        }
        else if (signalingType.equals(Keys.REQUEST_VIDEO_CALL_CANCELLED) && sipMessageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.request_switch_video_cancelled));
            sipMessageReceiver.requestToVideoCallCancelled(message);
        }
        else if (signalingType.equals(Keys.DECLINE_CALL_USER_BUSY) && sipMessageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.other_user_busy_call_declined));
            sipMessageReceiver.declineCallUserBusyMessageReceived(message);
        }
        else {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.unknown_signalling_type) + signalingType );
        }
    }
}