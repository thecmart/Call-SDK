package com.callsdk.ui;

import static com.callsdk.ui.VideoCallFragment.TAG;

import android.util.Log;

import java.util.HashMap;
import java.util.Map;

import firestream.chat.namespace.Fire;
import io.reactivex.disposables.Disposable;
import sdk.guru.common.RX;

public class FirebaseMessageReceiver {

    public Disposable senderDisposable;
    private WebRTCMessageReceiverInterface webRTCMessageReceiverInterface;
    private MessageReceiverGateway messageReceiverGateway;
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
        senderDisposable = Fire.stream().getSendableEvents().getMessages().pastAndNewEvents().observeOn(RX.main()).subscribe(messageEvent -> {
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

        Fire.stream().manage(senderDisposable);
    }

    // Connect the interfaces to the gateways. There is the WebRTC gateway and the SIP message gateway.
    public void connectWebRTCInterfaceEvents(WebRTCMessageReceiverInterface webRTCMessageReceiverInterface) {
        this.webRTCMessageReceiverInterface = webRTCMessageReceiverInterface;
    }

    public void connectSIPInterfaceEvents(MessageReceiverGateway messageReceiverGateway) {
        this.messageReceiverGateway = messageReceiverGateway;
    }


    // Here the message is processed. It is sent to the appropriate gateway.
    public void onMessageReceived (HashMap<String, Object> message, String signalingType) {

        if (signalingType.equals(Keys.ICE) && webRTCMessageReceiverInterface != null) {
            Log.d(TAG, "Ice candidate message received");
            webRTCMessageReceiverInterface.iceCandidateReceived(message);
        }
        else if (signalingType.equals(Keys.OFFER_SDP) && webRTCMessageReceiverInterface != null) {
            Log.d(TAG, "Offer sdp message received");
            webRTCMessageReceiverInterface.offerSDPReceived(message);
        }
        else if (signalingType.equals(Keys.ANSWER_SDP) && webRTCMessageReceiverInterface != null) {
            Log.d(TAG, "Answer sdp message received");
            webRTCMessageReceiverInterface.answerSDPReceived(message);
        }
        else if (signalingType.equals(Keys.START_CALL) && messageReceiverGateway != null) {
            Log.d(TAG, "Start call from other user message received");
            messageReceiverGateway.startCallFromOtherUserMessageReceived(message);
        }
        else if (signalingType.equals(Keys.NOTIFY_OTHER_USER_READY) && messageReceiverGateway != null) {
            Log.d(TAG, "Other user ready message received");
            messageReceiverGateway.otherUserReadyMessageReceived(message);
        }
        else if (signalingType.equals(Keys.HANGUP) && messageReceiverGateway != null) {
            Log.d(TAG, "Remote hangup triggered");
            messageReceiverGateway.hangupMessageReceived(message);
        }
        else if (signalingType.equals(Keys.ACCEPT_CALL) && messageReceiverGateway != null) {
            Log.d(TAG, "Call accepted by other user");
            messageReceiverGateway.acceptCallMessageReceived(message);
        }
        else if (signalingType.equals(Keys.DECLINE_CALL) && messageReceiverGateway != null) {
            Log.d(TAG, "Call declined by other user");
            messageReceiverGateway.declineCallMessageReceived(message);
        }
        else if (signalingType.equals(Keys.DISCONNECT_WITH_ERROR) && messageReceiverGateway != null) {
            Log.d(TAG, "Other user disconnected with error");
            messageReceiverGateway.disconnectWithErrorMessageReceived(message);
        }
        else if (signalingType.equals(Keys.CALL_CANCELLED) && messageReceiverGateway != null) {
            Log.d(TAG, "Call cancelled by other user");
            messageReceiverGateway.callCancelled(message);
        }
        else if (signalingType.equals(Keys.REQUEST_SWITCH_TO_VIDEO_CALL) && messageReceiverGateway != null) {
            Log.d(TAG, "Request to switch to video call received");
            messageReceiverGateway.requestToSwitchToVideoCallReceived(message);
        }
        else if (signalingType.equals(Keys.REQUEST_VIDEO_CALL_DENIED) && messageReceiverGateway != null) {
            Log.d(TAG, "Request to switch to video call denied");
            messageReceiverGateway.requestToVideoCallDenied(message);
        }
        else if (signalingType.equals(Keys.REQUEST_VIDEO_CALL_CANCELLED) && messageReceiverGateway != null) {
            Log.d(TAG, "Request to switch to video call cancelled");
            messageReceiverGateway.requestToVideoCallCancelled(message);
        }
        else {
            Log.d(TAG, "Unknown signaling type: " + signalingType );
        }
    }
}