package com.webRTC.webrtc_new;

import android.app.Application;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.media.AudioAttributes;
import android.net.Uri;

import com.callsdk.actualCore.CallManager;
import com.callsdk.actualCore.Config;
import com.callsdk.actualCore.Keys;
import com.callsdk.call_sdk_firebase_authentication.FirebaseAuthState;
import com.callsdk.call_sdk_firebase_messaging.FirebaseMessageSender;
import com.callsdk.call_sdk_notifications.CallNotificationHandler;
import com.callsdk.call_sdk_notifications.FirebaseTokenProcessor;
import com.callsdk.call_sdk_notifications.WebRTCNotificationManager;
import com.callsdk.sip.SIPMessageReceiverGateway;
import com.callsdk.sip.SIPMessageSenderGateway;
import com.callsdk.webrtc.WebRTCMessageReceiverGateway;
import com.callsdk.webrtc.WebRTCMessageSenderGateway;
import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.FirebaseMessaging;
import com.webRTC.webrtc_new.FirebaseQueryPack.UserSearchActivity;

import firestream.chat.namespace.Fire;
import firestream.chat.realtime.RealtimeService;

public class MainApplication extends Application {

    private static final String TAG = MainApplication.class.getSimpleName();
    WebRTCNotificationManager webRTCNotificationManager;

    @Override
    public void onCreate() {
        super.onCreate();

        FirebaseMessaging.getInstance().isAutoInitEnabled();

        // TODO: Get rid of this and see what happens.
        webRTCNotificationManager = WebRTCNotificationManager.getInstance(this);
        webRTCNotificationManager.registerNotificationChannelChannel(
                "ultra", "mega", "description hier EYY!");

        // Debug.waitForDebugger();

        // The Firebase app is responsible for the background connection with firebase.
        FirebaseApp.initializeApp(this);
        // Fire Stream is responsible for the packaging of data and direct communicating with Firebase.
        Fire.stream().initialize(this, new RealtimeService());
        // Do we need this set to false? Why would we need the messages saved?
        Fire.stream().getConfig().deleteMessagesOnReceipt = false;
        Fire.stream().getConfig().emitEventForLastMessage = true;
        // Must instantiate the config instance here before we do anything else with it.
        Config.getInstance();
        // This is the number of milliseconds before a call that rings is cancelled due to the other user not responding.
        Config.setRingTimeoutTime(120000);
        // The number of milliseconds a call will go on for before it times out.
        Config.setCallTimeoutTime(3600000);
        // This is the default avatar image placeholder.
        Config.setDefaultProfilePlaceholder(R.drawable.icn_100_profile);
        // This is the STUN Server that is used to generate the ICE candidates.
        Config.setStunServer("stun:stun.l.google.com:19302");
        // This is the number of milliseconds it will take the app to declare the user offline if it does not receive any online report from the other user.
        Config.setOnlineCheckTimeoutTime(15000);
        // This is the number of milliseconds it will take the phone to send another online report to the other phone it is making a call to.
        Config.setOnlineReportInterval(5000);
        // This is the firebase server key that is needed for the firebase push messaging to work.
        // TODO: This doesn't work yet, I have to figure out how to get it into the header of the FirebaseMessagingRetrofitClient.
        Config.setFirebaseMessagingServerKey("AAAA2vKXx28:APA91bFzEe1Se4Vz2Yg2mNTrqTPj8sAOuatIaqd38kCUhnKaZ99hvyXXAO8CVdGEDRMnfwXEsWhdjFAT8kG5_9eC8OKJcNZzyZAu0pYQBacZi29CDcJIid9r7I0yyQeCybn5WWfcSUya");

        // These are all of the interfaces that communicate with firebase for various reasons.
        CallManager.getInstance().setSIPMessageReceiverGateway(new SIPMessageReceiverGateway());
        CallManager.getInstance().setSIPMessageSenderGatewayInterface(new SIPMessageSenderGateway());

        CallManager.getInstance().setWebRTCMessageReceiverGateway(new WebRTCMessageReceiverGateway());
        CallManager.getInstance().setWebRTCMessageSenderGatewayInterface(new WebRTCMessageSenderGateway());

        CallManager.getInstance().setFirebaseMessageSenderInterface(new FirebaseMessageSender() {});
        CallManager.getInstance().setFirebaseTokenProcessor(new FirebaseTokenProcessor() {});

        CallManager.getInstance().setCallNotificationInterface(new CallNotificationHandler());
        CallManager.getInstance().setQueryInterface(new UserSearchActivity());

        CallManager.getInstance().setFirebaseAuthenticator(new FirebaseAuthState());

        // FCM push notification setup.

        Uri soundUri = Uri.parse("android.resource://" + getApplicationContext().getPackageName() + "/" + R.raw.bell_phone);

        // Creating an Audio Attribute
        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_ALARM)
                .build();

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            NotificationManager notificationManager = (NotificationManager) getSystemService(NotificationManager.class);
            NotificationChannel channel = new NotificationChannel("news", "news", NotificationManager.IMPORTANCE_HIGH);
            channel.setImportance(NotificationManager.IMPORTANCE_HIGH);
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[] { 1000, 2000, 3000, 4000, 5000 });
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            channel.setDescription(Keys.CALL_NOTIFICATIONS);
            channel.setImportance(NotificationManager.IMPORTANCE_HIGH);
            channel.setSound(soundUri,audioAttributes);
            channel.enableLights(true);
            channel.enableVibration(true);
            notificationManager.createNotificationChannel(channel);
        }

        Context context = this;
        Config.setContext(context);
    }
}