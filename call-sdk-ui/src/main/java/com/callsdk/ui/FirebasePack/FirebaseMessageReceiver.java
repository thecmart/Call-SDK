package com.callsdk.ui.FirebasePack;

import static com.callsdk.ui.actualUI.VideoCallFragment.TAG;

import android.util.Log;

import com.callsdk.ui.SIPMessagingPack.MessageReceiverGateway;
import com.callsdk.ui.WebRTCMessagingPack.WebRTCMessageReceiverInterface;
import com.callsdk.ui.actualCore.Keys;

import java.util.HashMap;
import java.util.Map;

import firestream.chat.namespace.Fire;
import io.reactivex.disposables.Disposable;
import sdk.guru.common.RX;

public class FirebaseMessageReceiver {

    public Disposable sender;
    private WebRTCMessageReceiverInterface webRTCMessageReceiver;
    private MessageReceiverGateway messageReceiver;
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
                Object textObject = message.get("signaling-type");
                    if (textObject instanceof String) {
                        String signalingType = (String) textObject;
                        Log.d(Keys.MESSAGE_RECEIVED_TAG, signalingType);
                        onMessageReceived((HashMap) message, signalingType);
                    } else {
                        Log.d(Keys.MESSAGE_RECEIVED_TAG, "No signaling-type present in message!");
                    }
            }
        });

        Fire.stream().manage(sender);
    }

    // Connect the interfaces to the gateways. There is the WebRTC gateway and the SIP message gateway.
    public void connectWebRTCInterfaceEvents(WebRTCMessageReceiverInterface webRTCMessageReceiverInterface) {
        this.webRTCMessageReceiver = webRTCMessageReceiverInterface;
    }

    public void connectSIPInterfaceEvents(MessageReceiverGateway messageReceiverGateway) {
        this.messageReceiver = messageReceiverGateway;
    }


    // Here the message is processed. It is sent to the appropriate gateway.
    public void onMessageReceived (HashMap<String, Object> message, String signalingType) {

        if (signalingType.equals(Keys.ICE) && webRTCMessageReceiver != null) {
            Log.d(TAG, "Ice candidate message received");
            webRTCMessageReceiver.iceCandidateReceived(message);
        }
        else if (signalingType.equals(Keys.OFFER_SDP) && webRTCMessageReceiver != null) {
            Log.d(TAG, "Offer sdp message received");
            webRTCMessageReceiver.offerSDPReceived(message);
        }
        else if (signalingType.equals(Keys.ANSWER_SDP) && webRTCMessageReceiver != null) {
            Log.d(TAG, "Answer sdp message received");
            webRTCMessageReceiver.answerSDPReceived(message);
        }
        else if (signalingType.equals(Keys.START_CALL) && messageReceiver != null) {
            Log.d(TAG, "Start call from other user message received");
            messageReceiver.startCallFromOtherUserMessageReceived(message);
        }
        else if (signalingType.equals(Keys.NOTIFY_OTHER_USER_READY) && messageReceiver != null) {
            Log.d(TAG, "Other user ready message received");
            messageReceiver.otherUserReadyMessageReceived(message);
        }
        else if (signalingType.equals(Keys.HANGUP) && messageReceiver != null) {
            Log.d(TAG, "Remote hangup triggered");
            messageReceiver.hangupMessageReceived(message);
        }
        else if (signalingType.equals(Keys.ACCEPT_CALL) && messageReceiver != null) {
            Log.d(TAG, "Call accepted by other user");
            messageReceiver.acceptCallMessageReceived(message);
        }
        else if (signalingType.equals(Keys.DECLINE_CALL) && messageReceiver != null) {
            Log.d(TAG, "Call declined by other user");
            messageReceiver.declineCallMessageReceived(message);
        }
        else if (signalingType.equals(Keys.DISCONNECT_WITH_ERROR) && messageReceiver != null) {
            Log.d(TAG, "Other user disconnected with error");
            messageReceiver.disconnectWithErrorMessageReceived(message);
        }
        else if (signalingType.equals(Keys.CALL_CANCELLED) && messageReceiver != null) {
            Log.d(TAG, "Call cancelled by other user");
            messageReceiver.callCancelled(message);
        }
        else if (signalingType.equals(Keys.REQUEST_SWITCH_TO_VIDEO_CALL) && messageReceiver != null) {
            Log.d(TAG, "Request to switch to video call received");
            messageReceiver.requestToSwitchToVideoCallReceived(message);
        }
        else if (signalingType.equals(Keys.REQUEST_VIDEO_CALL_DENIED) && messageReceiver != null) {
            Log.d(TAG, "Request to switch to video call denied");
            messageReceiver.requestToVideoCallDenied(message);
        }
        else if (signalingType.equals(Keys.REQUEST_VIDEO_CALL_CANCELLED) && messageReceiver != null) {
            Log.d(TAG, "Request to switch to video call cancelled");
            messageReceiver.requestToVideoCallCancelled(message);
        }
        else {
            Log.d(TAG, "Unknown signaling type: " + signalingType );
        }
    }
}