package com.callsdk.ui;

import static com.callsdk.ui.VideoCallFragment.TAG;

import android.content.Context;
import android.util.Log;

import org.webrtc.AudioSource;
import org.webrtc.AudioTrack;
import org.webrtc.Camera1Enumerator;
import org.webrtc.Camera2Enumerator;
import org.webrtc.CameraEnumerator;
import org.webrtc.DataChannel;
import org.webrtc.DefaultVideoDecoderFactory;
import org.webrtc.DefaultVideoEncoderFactory;
import org.webrtc.EglBase;
import org.webrtc.IceCandidate;
import org.webrtc.MediaConstraints;
import org.webrtc.MediaStream;
import org.webrtc.PeerConnection;
import org.webrtc.PeerConnectionFactory;
import org.webrtc.RtpReceiver;
import org.webrtc.SdpObserver;
import org.webrtc.SessionDescription;
import org.webrtc.SurfaceTextureHelper;
import org.webrtc.VideoCapturer;
import org.webrtc.VideoSource;
import org.webrtc.VideoTrack;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import io.reactivex.Observable;
import io.reactivex.subjects.PublishSubject;

public class CallManager implements SIPMessageReceiverGatewayInterface, WebRTCMessageReceiverGatewayInterface {

    public CallDelegate callDelegate;
    public static CallObject currentCall;
    private static CallManager instance;
    private static String myUserId;
    private static String otherUserId;
    public EglBase rootEglBase;
    private SurfaceViewWrapper localVideoView;
    private SurfaceViewWrapper remoteVideoView;
    private PeerConnectionFactory factory;
    private Context context;
    public PeerConnection peerConnection;
    private Boolean initiator;
    // Only the video call works right now, so the call type variable is not accessed.
    private Integer callType;
    public VideoCapturer videoCapturer;
    protected PublishSubject<String> publishSubject = PublishSubject.create();
    protected PublishSubject<String> publishSubjectDisconnectWithErrorMessage = PublishSubject.create();
    private SIPMessageSenderGateway sipMessageSenderGateway;
    private WebRTCMessageSenderGateway webRTCMessageSenderGateway;
    // I don't know if I need to hold these two variables in the Call Manager or not. See line 83.
    private SIPMessageReceiverGateway sipMessageReceiverGateway;
    private WebRTCMessageReceiverGateway webRTCMessageReceiverGateway;
    private WeakReference<ConnectActivity> connectActivityWeakReference;
    private AudioTrack localAudioTrack;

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
        setFirebaseSignaling();
    }

    // The Connect Activiy has to talk to the Call Manager in order to start calls.
    public void setConnectActivityWeakReferece(ConnectActivity connectActivity) {
        this.connectActivityWeakReference = new WeakReference<> (connectActivity);
    }

    // See my description on the firebase signaling.
    private void setFirebaseSignaling() {
        this.sipMessageSenderGateway = new SIPMessageSenderGateway();
        this.webRTCMessageSenderGateway = new WebRTCMessageSenderGateway();
        // I don't know if I need to hold these two variables in the Call Manager or not.
        this.sipMessageReceiverGateway = new SIPMessageReceiverGateway(this);
        this.webRTCMessageReceiverGateway = new WebRTCMessageReceiverGateway(this);
    }

    // Presently there is only one other user and the ID of him is stored here.
    public static void setOtherUserId(String otherUserId) {
        CallManager.otherUserId = otherUserId;
    }

    public String getOtherUserId () {
        return otherUserId;
    }

    // This is called from where the user signs in, in the Connect Activity
    public static void setMyUserId(String myUserId) {
        CallManager.myUserId = myUserId;
    }

    // IDKWTF this is but the WebRTC needs it to function.
    public void createRootEglBase() {
        rootEglBase = EglBase.create();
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
        Log.d("WEBRTCD", "Ice added");
        peerConnection.addIceCandidate(new IceCandidate((String) currentIceCandidate.get("id"), Integer.parseInt(currentIceCandidate.get("label") + ""), (String) currentIceCandidate.get("sdp")));
    }

    @Override
    public void onOfferSDPReceived(String sdp) {
        offerReceived(sdp);
    }

    @Override
    public void onAnswerSDPReceived(String sdp) {
        answerReceived(sdp);
    }

    // END of WebRTC Message Receiver Gateway Interface Methods

    // Do we need this here or can we make it our own separate class?
    private static class SimpleSdpObserver implements SdpObserver {

        @Override
        public void onCreateSuccess(SessionDescription sessionDescription) {

        }

        @Override
        public void onSetSuccess() {

        }

        @Override
        public void onCreateFailure(String s) {

        }

        @Override
        public void onSetFailure(String s) {

        }
    }

    // Do we need this here or can we make it our own separate class?
    private static class SimplePeerConnectionObserver implements PeerConnection.Observer {

        @Override
        public void onSignalingChange(PeerConnection.SignalingState signalingState) {

        }

        @Override
        public void onIceConnectionChange(PeerConnection.IceConnectionState iceConnectionState) {

        }

        @Override
        public void onIceConnectionReceivingChange(boolean b) {

        }

        @Override
        public void onIceGatheringChange(PeerConnection.IceGatheringState iceGatheringState) {

        }

        @Override
        public void onIceCandidate(IceCandidate iceCandidate) {

        }

        @Override
        public void onIceCandidatesRemoved(IceCandidate[] iceCandidates) {

        }

        @Override
        public void onAddStream(MediaStream mediaStream) {

        }

        @Override
        public void onRemoveStream(MediaStream mediaStream) {

        }

        @Override
        public void onDataChannel(DataChannel dataChannel) {

        }

        @Override
        public void onRenegotiationNeeded() {

        }

        @Override
        public void onAddTrack(RtpReceiver rtpReceiver, MediaStream[] mediaStreams) {

        }

        @Override
        public void onConnectionChange(PeerConnection.PeerConnectionState newState) {

        }
    }

    // This is triggered from the ConnectActivity.
    public void initiateCall(String otherUserId, CallDelegate callDelegate, Context context, Boolean initiator, Integer callType) {

        this.context = context;
        currentCall = new CallObject(callType, initiator, otherUserId);
        this.otherUserId = otherUserId;
        this.callDelegate = callDelegate;
        this.initiator = initiator;
        this.callType = callType;
        createConnection();
    }

    private void createConnection() {
        localVideoView = callDelegate.getLocalVideoView();
        remoteVideoView = callDelegate.getRemoteVideoView();

        // Initialize peer connection factory.
        PeerConnectionFactory.InitializationOptions initializationOptions = PeerConnectionFactory.InitializationOptions.builder(context)
                .setEnableInternalTracer(true)
                .setFieldTrials("WebRTC-H264HighProfile/Enabled/")
                .createInitializationOptions();
        PeerConnectionFactory.initialize(initializationOptions);

        PeerConnectionFactory.Options options = new PeerConnectionFactory.Options();
        options.disableEncryption = true;
        options.disableNetworkMonitor = true;

        factory = PeerConnectionFactory.builder()
                .setOptions(options)
                .setVideoDecoderFactory(new DefaultVideoDecoderFactory(rootEglBase.getEglBaseContext()))
                .setVideoEncoderFactory(new DefaultVideoEncoderFactory(rootEglBase.getEglBaseContext(), true, true))
                .createPeerConnectionFactory();

        // Create video track form camera and show it.
        VideoCapturer videoCapturer = createVideoCapturer();
        if(videoCapturer == null) {
            finish();
            return;
        }
        VideoSource videoSource = factory.createVideoSource(false);
        SurfaceTextureHelper surfaceTextureHelper = SurfaceTextureHelper.create(Thread.currentThread().getName(), rootEglBase.getEglBaseContext());
        videoCapturer.initialize(surfaceTextureHelper, context, videoSource.getCapturerObserver());
        videoCapturer.startCapture(1240, 720, 30);
        this.videoCapturer = videoCapturer;

        VideoTrack localVideoTrack = factory.createVideoTrack(myUserId + "video", videoSource);
        localVideoTrack.addSink(localVideoView);

        // Create peer connection.
        ArrayList<PeerConnection.IceServer> iceServers = new ArrayList<>();
        iceServers.add(PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer());
        PeerConnection.Observer pcObserver = new SimplePeerConnectionObserver() {

            // When the ICE servers are found by the system, they are then sent to the other user.
            @Override
            public void onIceCandidate(IceCandidate iceCandidate) {

                Map<String, Object> ice = new HashMap<>();
                ice.put("label", iceCandidate.sdpMLineIndex);
                ice.put("id", iceCandidate.sdpMid);
                ice.put("sdp", iceCandidate.sdp);
                webRTCMessageSenderGateway.sendIceCandidates(ice);
            }

            // Add the incoming media streams to the local WebRTC system
            @Override
            public void onAddStream(MediaStream mediaStream) {
                VideoTrack remoteVideoTrack = mediaStream.videoTracks.get(0);
                if(mediaStream.audioTracks.size() > 0) {
                    AudioTrack remoteAudioTrack = mediaStream.audioTracks.get(0);
                    remoteAudioTrack.setEnabled(true);
                }
                remoteVideoTrack.setEnabled(true);
                remoteVideoTrack.addSink(remoteVideoView);
            }
        };
        peerConnection = factory.createPeerConnection(iceServers, pcObserver);

        // Create audio track.
        MediaConstraints audioConstraints = new MediaConstraints();
        AudioSource audioSource = factory.createAudioSource(audioConstraints);
        AudioTrack localAudioTrack = factory.createAudioTrack(myUserId + "audio", audioSource);
        this.localAudioTrack = localAudioTrack;
        peerConnection.setAudioRecording(true);
        peerConnection.setAudioPlayout(true);

        // Add stream to peer connection.
        MediaStream mediaStream = factory.createLocalMediaStream(myUserId);
        mediaStream.addTrack(localAudioTrack);
        mediaStream.addTrack(localVideoTrack);
        peerConnection.addStream(mediaStream);

        if (initiator) {
            doCall();
        }
        else {
            doAnswer();
        }
    }

    private void doCall() {

        MediaConstraints mediaConstraints = new MediaConstraints();
        mediaConstraints.mandatory.add(new MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"));
        mediaConstraints.mandatory.add(new MediaConstraints.KeyValuePair("OfferToReceiveVideo", "true"));
        peerConnection.createOffer(new SimpleSdpObserver() {

            // Once the peerConnection object is set up locally, the SDP offer can be sent to the other user.
            @Override
            public void onCreateSuccess(SessionDescription sessionDescription) {
                peerConnection.setLocalDescription(new SimpleSdpObserver(), sessionDescription);
                webRTCMessageSenderGateway.sendOffer(sessionDescription);
            }

            @Override
            public void onCreateFailure(String s) {
                Log.d("OFFER", s);
            }
        }, mediaConstraints);
    }

    // This notifies the other user that you are now ready to accept their call.
    private void doAnswer() {
        sipMessageSenderGateway.notifyOtherUserReady();
    }

    public void offerReceived(String sdp) {
        // In response to receiving an offer, the answer SDP is created and sent to the caller.
        MediaConstraints mediaConstraints = new MediaConstraints();
        mediaConstraints.mandatory.add(new MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"));
        mediaConstraints.mandatory.add(new MediaConstraints.KeyValuePair("OfferToReceiveVideo", "true"));
        peerConnection.setRemoteDescription(new SimpleSdpObserver(), new SessionDescription(SessionDescription.Type.OFFER, sdp));
        peerConnection.createAnswer(new SimpleSdpObserver() {
            @Override
            public void onCreateSuccess(SessionDescription sessionDescription) {
                peerConnection.setLocalDescription(new SimpleSdpObserver(), sessionDescription);
                webRTCMessageSenderGateway.sendAnswer(sessionDescription);
            }
        }, mediaConstraints);
    }

    public void answerReceived(String sdp) {
        peerConnection.setRemoteDescription(new SimpleSdpObserver(), new SessionDescription(SessionDescription.Type.ANSWER, sdp));
    }

    // Triggered if the other caller ends the call.
    public void remoteHangup() {
        peerConnection.close();
        callDelegate.endCall(Keys.REMOTE_HANGUP);
        // Must remove the active call here once that is set up.
    }

    // Triggered if you end the call.
    public void localHangup() {
        sipMessageSenderGateway.hangup();
        peerConnection.close();
        callDelegate.endCall(Keys.LOCAL_HANGUP);
        // Must remove the active call here once that is set up.
    }

    public void switchCamera() {
        new CameraSwitcher(videoCapturer);
    }

    public void toggleAudioMute(Boolean enabled) {
        localAudioTrack.setEnabled(enabled);
    }

    private VideoCapturer createVideoCapturer() {
        VideoCapturer videoCapturer;

        CameraEnumerator enumerator;
        if(Camera2Enumerator.isSupported(context))

            enumerator = new Camera2Enumerator(context);
        else
            enumerator = new Camera1Enumerator(true);

        for (String device : enumerator.getDeviceNames()) {
            if(enumerator.isFrontFacing(device)) {
                videoCapturer = enumerator.createCapturer(device, null);
                if(videoCapturer != null)
                    return videoCapturer;
            }
        }

        for (String device : enumerator.getDeviceNames()) {
            if(!enumerator.isFrontFacing(device)) {
                videoCapturer = enumerator.createCapturer(device, null);
                if(videoCapturer != null)
                    return videoCapturer;
            }
        }
        return null;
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
    private void finish() {
        peerConnection.close();
        callDelegate.endCall(Keys.LOCAL_HANGUP);
    }
}
