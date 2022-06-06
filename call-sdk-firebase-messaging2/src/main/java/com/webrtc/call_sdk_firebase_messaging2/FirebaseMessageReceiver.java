package com.webrtc.call_sdk_firebase_messaging2;

import android.util.Log;

import com.callsdk.ui.SIPMessagingPack.SIPMessageReceiverGatewayInterface;
import com.callsdk.ui.WebRTCMessagingPack.WebRTCMessageReceiverGatewayInterface;
import com.callsdk.ui.actualCore.Config;
import com.callsdk.ui.actualCore.Keys;
import com.callsdk.ui.actualUI.VideoCallFragment;
import com.webrtc.call_sdk_ui.R;

import java.util.HashMap;
import java.util.Map;

import firestream.chat.namespace.Fire;
import io.reactivex.disposables.Disposable;
import sdk.guru.common.RX;

public class FirebaseMessageReceiver {

    public Disposable sender;
    private WebRTCMessageReceiverGatewayInterface webRTCMessageReceiver;
    private SIPMessageReceiverGatewayInterface messageReceiver;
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
        sender = Fire.stream().getSendableEvents().getMessages().pastAndNewEvents().observeOn(RX.main()).subscribe(messageEvent -> {
            if (messageEvent.isAdded()) {
//                messageEvent.get().getBodyString("signaling-type");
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

        Fire.stream().manage(sender);
    }

    // Connect the interfaces to the gateways. There is the WebRTC gateway and the SIP message gateway.
    public void connectWebRTCInterfaceEvents(WebRTCMessageReceiverGatewayInterface webRTCMessageReceiverInterface) {
        this.webRTCMessageReceiver = webRTCMessageReceiverInterface;
    }

    public void connectSIPInterfaceEvents(SIPMessageReceiverGatewayInterface messageReceiverGateway) {
        this.messageReceiver = messageReceiverGateway;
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
        else if (signalingType.equals(Keys.START_CALL) && messageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.start_call_message_received));
            messageReceiver.startCallFromOtherUserMessageReceived(message);
        }
        else if (signalingType.equals(Keys.NOTIFY_OTHER_USER_READY) && messageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.other_user_ready_message_received));
            messageReceiver.otherUserReadyMessageReceived(message);
        }
        else if (signalingType.equals(Keys.HANGUP) && messageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.remote_hangup));
            messageReceiver.hangupMessageReceived(message);
        }
        else if (signalingType.equals(Keys.ACCEPT_CALL) && messageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.other_user_call_accepted));
            messageReceiver.acceptCallMessageReceived(message);
        }
        else if (signalingType.equals(Keys.DECLINE_CALL) && messageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.other_user_call_declined));
            messageReceiver.declineCallMessageReceived(message);
        }
        else if (signalingType.equals(Keys.DISCONNECT_WITH_ERROR) && messageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.error_other_user_disconnected));
            messageReceiver.disconnectWithErrorMessageReceived(message);
        }
        else if (signalingType.equals(Keys.CALL_CANCELLED) && messageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.other_user_call_cancelled));
            messageReceiver.callCancelled(message);
        }
        else if (signalingType.equals(Keys.REQUEST_SWITCH_TO_VIDEO_CALL) && messageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.request_switch_to_video));
            messageReceiver.requestToSwitchToVideoCallReceived(message);
        }
        else if (signalingType.equals(Keys.REQUEST_VIDEO_CALL_DENIED) && messageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.request_switch_video_denied));
            messageReceiver.requestToVideoCallDenied(message);
        }
        else if (signalingType.equals(Keys.REQUEST_VIDEO_CALL_CANCELLED) && messageReceiver != null) {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.request_switch_video_cancelled));
            messageReceiver.requestToVideoCallCancelled(message);
        }
        else {
            Log.d(VideoCallFragment.TAG, Config.getContext().getString(R.string.unknown_signalling_type) + signalingType );
        }
    }
}