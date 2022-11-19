package com.callsdk.core.WebRTCPack;

import android.content.Context;
import android.util.Log;

import com.callsdk.core.actualCore.CallManager;
import com.callsdk.core.actualCore.CameraSwitcher;
import com.callsdk.core.actualCore.Config;
import com.callsdk.core.actualCore.Keys;
import com.callsdk.core.actualUI.SurfaceViewWrapper;
import com.callsdk.core.R;

import org.webrtc.AudioSource;
import org.webrtc.AudioTrack;
import org.webrtc.Camera1Enumerator;
import org.webrtc.Camera2Enumerator;
import org.webrtc.CameraEnumerator;
import org.webrtc.DefaultVideoDecoderFactory;
import org.webrtc.DefaultVideoEncoderFactory;
import org.webrtc.EglBase;
import org.webrtc.IceCandidate;
import org.webrtc.MediaConstraints;
import org.webrtc.MediaStream;
import org.webrtc.PeerConnection;
import org.webrtc.PeerConnectionFactory;
import org.webrtc.SessionDescription;
import org.webrtc.SurfaceTextureHelper;
import org.webrtc.VideoCapturer;
import org.webrtc.VideoSource;
import org.webrtc.VideoTrack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import firestream.chat.namespace.Fire;

public class WebRTC {

    private PeerConnectionFactory factory;
    public EglBase rootEglBase;
    private Context context;
    public PeerConnection peerConnection;
    public VideoCapturer videoCapturer;
    public AudioTrack localAudioTrack;
    private Integer callType;
    public VideoTrack localVideoTrack;
    public SurfaceViewWrapper localVideoView;

    // We need to instantiate the EglBase here for the video transmission. The view objects in the VideoCallFragment need it in order to work.

    public WebRTC () {
        rootEglBase = EglBase.create();
    }

    // The surface view wrappers are null if this is an audio call.
    public void createConnection(SurfaceViewWrapper localVideoView, SurfaceViewWrapper remoteVideoView, Context context, Boolean initiator, Integer callType) {

        this.context = context;
        this.callType = callType;
        this.localVideoView = localVideoView;
        // The local video track only gets added if the callType = 1, I.E. If this is a video call.
        // That is why this variable is created here.
        VideoTrack localVideoTrack = null;

        // Initialize peer connection factory.
        PeerConnectionFactory.InitializationOptions initializationOptions = PeerConnectionFactory.InitializationOptions.builder(context)
                .setEnableInternalTracer(true)
                .setFieldTrials(Config.getContext().getString(R.string.webrtc_high_profile_enabled))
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

        // Create video track form camera and show it if it is a video call.
        if (callType == 1) {

            //create video track form camera and show it
            VideoCapturer videoCapturer = createVideoCapturer();
            if(videoCapturer == null){
                disconnectWithError();
                return;
            }

            // Need this as a class variable because we will need it to switch views later.
            this.videoCapturer = videoCapturer;

            // Creating the video stream.
            VideoSource videoSource = factory.createVideoSource(false);
            SurfaceTextureHelper surfaceTextureHelper = SurfaceTextureHelper.create(Thread.currentThread().getName(), rootEglBase.getEglBaseContext());
            videoCapturer.initialize(surfaceTextureHelper, context, videoSource.getCapturerObserver());
            videoCapturer.startCapture(1240, 720, 30);

            localVideoTrack = factory.createVideoTrack(Fire.stream().currentUserId() + Keys.VIDEO, videoSource);
            localVideoTrack.addSink(localVideoView);
            this.localVideoTrack = localVideoTrack;
        }

        // Create peer connection.
        ArrayList<PeerConnection.IceServer> iceServers = new ArrayList<>();
        iceServers.add(PeerConnection.IceServer.builder(Config.getStunServer()).createIceServer());
        PeerConnection.Observer pcObserver = new SimplePeerConnectionObserver() {

            // When the ICE servers are found by the system, they are then sent to the other user.
            @Override
            public void onIceCandidate(IceCandidate iceCandidate) {
                Map<String, Object> ice = new HashMap<>();
                ice.put(Keys.LABEL, iceCandidate.sdpMLineIndex);
                ice.put(Keys.ID, iceCandidate.sdpMid);
                ice.put(Keys.SDP, iceCandidate.sdp);
                CallManager.getInstance().sendIceCandidates(ice);
            }

            // Add the incoming media streams to the local WebRTC system.
            @Override
            public void onAddStream(MediaStream mediaStream) {
                if(mediaStream.audioTracks.size() > 0) {
                    AudioTrack remoteAudioTrack = mediaStream.audioTracks.get(0);
                    remoteAudioTrack.setEnabled(true);
                }
                if (callType == 1) {
                    VideoTrack remoteVideoTrack = mediaStream.videoTracks.get(0);
                    remoteVideoTrack.setEnabled(true);
                    remoteVideoTrack.addSink(remoteVideoView);
                }
            }
        };

        // Now the peer connection is started.
        peerConnection = factory.createPeerConnection(iceServers, pcObserver);

        // Create audio track.
        MediaConstraints audioConstraints = new MediaConstraints();
        AudioSource audioSource = factory.createAudioSource(audioConstraints);
        localAudioTrack = factory.createAudioTrack(Fire.stream().currentUserId() + Keys.AUDIO, audioSource);
        peerConnection.setAudioRecording(true);
        peerConnection.setAudioPlayout(true);

        // Add stream to peer connection.
        MediaStream mediaStream = factory.createLocalMediaStream(Fire.stream().currentUserId());
        mediaStream.addTrack(localAudioTrack);
        if (callType == 1) {
            mediaStream.addTrack(localVideoTrack);
        }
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
        mediaConstraints.mandatory.add(new MediaConstraints.KeyValuePair(Keys.OFFER_RECEIVE_AUDIO, Keys.TRUE));
        if (callType == 1) {
            mediaConstraints.mandatory.add(new MediaConstraints.KeyValuePair(Keys.OFFER_RECEIVE_VIDEO, Keys.TRUE));
        }
        else {
            mediaConstraints.mandatory.add(new MediaConstraints.KeyValuePair(Keys.OFFER_RECEIVE_VIDEO, Keys.FALSE));
        }
        peerConnection.createOffer(new SimpleSdpObserver() {

            // Once the peerConnection object is set up locally, the SDP offer can be sent to the other user.
            @Override
            public void onCreateSuccess(SessionDescription sessionDescription) {
                peerConnection.setLocalDescription(new SimpleSdpObserver(), sessionDescription);
                CallManager.getInstance().sendOfferSDP(sessionDescription);
            }

            @Override
            public void onCreateFailure(String s) {
                Log.d(Keys.OFFER, s);
            }
        }, mediaConstraints);
    }

    // This notifies the other user that you are now ready to accept their call.
    private void doAnswer() {
        CallManager.getInstance().notifyOtherUserReady();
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

    // This element is needed for the view in the VideoCallFragment to work.
    public EglBase getRootEglBase() {
        return rootEglBase;
    }

    public void offerReceived(String sdp) {
        // In response to receiving an offer SDP, the offer SDP is added to the session description and the answer SDP is created and sent to the caller.
        MediaConstraints mediaConstraints = new MediaConstraints();
        mediaConstraints.mandatory.add(new MediaConstraints.KeyValuePair(Keys.OFFER_RECEIVE_AUDIO, Keys.TRUE));
        mediaConstraints.mandatory.add(new MediaConstraints.KeyValuePair(Keys.OFFER_RECEIVE_VIDEO, Keys.TRUE));
        if (peerConnection != null) {
            peerConnection.setRemoteDescription(new SimpleSdpObserver(), new SessionDescription(SessionDescription.Type.OFFER, sdp));
            peerConnection.createAnswer(new SimpleSdpObserver() {
                @Override
                public void onCreateSuccess(SessionDescription sessionDescription) {
                    peerConnection.setLocalDescription(new SimpleSdpObserver(), sessionDescription);
                    CallManager.getInstance().sendAnswerSDP(sessionDescription);
                }
            }, mediaConstraints);
        }
    }

    // In response to receiving an answer SDP, the answer SDP is added to the session description.
    public void answerReceived(String sdp) {
        // If a message comes in as soon as the app starts, the peerConnection will still be null, therefore this if statement is needed.
        if (peerConnection != null) {
            peerConnection.setRemoteDescription(new SimpleSdpObserver(), new SessionDescription(SessionDescription.Type.ANSWER, sdp));
        }
    }

    // Here the ICE candidates that are received are sent the the peer connection.
    public void iceCandidateReceived(HashMap<String, Object> currentIceCandidate) {
        Log.d(Keys.WEBRTCD, Keys.ICE_ADDED);
        // If a message comes in as soon as the app starts, the peerConnection will still be null, therefore this if statement is needed.
        if (peerConnection != null) {
            peerConnection.addIceCandidate(new IceCandidate((String) currentIceCandidate.get(Keys.ID), Integer.parseInt(currentIceCandidate.get(Keys.LABEL) + ""), (String) currentIceCandidate.get(Keys.SDP)));
        }
    }

    // Triggered if the other caller ends the call.
    public void remoteHangup() {
        if (peerConnection != null) {
            peerConnection.close();
            endVideoCapture();
        }
        // Must remove the active call here once that is set up.
    }

    // Triggered if you end the call.
    public void localHangup() {
        if (peerConnection != null) {
            peerConnection.close();
            endVideoCapture();
        }
        // Must remove the active call here once that is set up.
    }

    public void clear() {
        if (peerConnection != null) {
            peerConnection.close();
            endVideoCapture();
        }
    }

    public void switchCamera() {
        new CameraSwitcher(videoCapturer);
    }

    public void toggleAudioMute(Boolean enabled) {
        localAudioTrack.setEnabled(enabled);
    }

    // This is triggered if there is an error in the startup process and the call has to be aborted.
    public void disconnectWithError() {
        CallManager.getInstance().disconnectWithError();
        if (peerConnection != null) {
            peerConnection.close();
            endVideoCapture();
        }
    }

    // One has to remove the sink or else the app will continuously emit a message that the surface is null.
    private void endVideoCapture() {
        if (localVideoTrack != null) {
            localVideoTrack.removeSink(localVideoView);
        }
    }
}
