package com.webRTC.call_sdk;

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
import com.callsdk.sip.SIPMessageReceiverGateway;
import com.callsdk.sip.SIPMessageSenderGateway;
import com.callsdk.webrtc.WebRTCMessageReceiverGateway;
import com.callsdk.webrtc.WebRTCMessageSenderGateway;
import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.FirebaseMessaging;
import com.webRTC.call_sdk.FirebaseQueryPack.UserSearchActivity;

import firestream.chat.namespace.Fire;
import firestream.chat.realtime.RealtimeService;

public class MainApplication extends Application {

    private static final String TAG = MainApplication.class.getSimpleName();

    @Override
    public void onCreate() {
        super.onCreate();

        FirebaseMessaging.getInstance().isAutoInitEnabled();

        // Debug.waitForDebugger();

        // The Firebase app is responsible for the background connection with firebase.
        FirebaseApp.initializeApp(this);
        // Fire Stream is responsible for the packaging of data and direct communicating with Firebase.
        Fire.stream().initialize(this, new RealtimeService());
        // These two settings are needed for the app to be able to receive the latest messages, even if the phone was asleep.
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
        Config.setOnlineCheckTimeoutTime(30000);
        // This is the number of milliseconds it will take the phone to send another online report to the other phone it is making a call to.
        Config.setOnlineReportInterval(5000);
        // This is the Firebase server key needed for sending firebase push notifications from one phone to another.
        Config.setServerKey("AAAA2vKXx28:APA91bFzEe1Se4Vz2Yg2mNTrqTPj8sAOuatIaqd38kCUhnKaZ99hvyXXAO8CVdGEDRMnfwXEsWhdjFAT8kG5_9eC8OKJcNZzyZAu0pYQBacZi29CDcJIid9r7I0yyQeCybn5WWfcSUya");

        // These are all of the interfaces that communicate with firebase for various reasons.

        // These are the classes that connect the CallManager to the messengers that send and receive non-WebRTC messages from firebase.
        CallManager.getInstance().setSIPMessageReceiverGateway(new SIPMessageReceiverGateway());
        CallManager.getInstance().setSIPMessageSenderGatewayInterface(new SIPMessageSenderGateway());

        // These are the classes that connect the CallManager to the messengers that send and receive WebRTC messages from firebase.
        CallManager.getInstance().setWebRTCMessageReceiverGateway(new WebRTCMessageReceiverGateway());
        CallManager.getInstance().setWebRTCMessageSenderGatewayInterface(new WebRTCMessageSenderGateway());

        // This is the class that directly sends all messages to firebase
        CallManager.getInstance().setFirebaseMessageSenderInterface(new FirebaseMessageSender() {});
        // This is the class that sets this user's individual firebase token, which is needed for sending Firebase Cloud Messages (FCM) to each other.
        CallManager.getInstance().setFirebaseTokenProcessor(new FirebaseTokenProcessor() {});

        // This is the Class that sends the Firebase Cloud messages.
        CallManager.getInstance().setCallNotificationInterface(new CallNotificationHandler());
        CallManager.getInstance().setQueryInterface(new UserSearchActivity());

        // This is the Class that handles the firebase authentication.
        CallManager.getInstance().setFirebaseAuthenticator(new FirebaseAuthState());

        // FCM push notification setup.
        Uri soundUri = Uri.parse("android.resource://" + getApplicationContext().getPackageName() + "/" + R.raw.bell_phone);

        // Creating an Audio Attribute
        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_ALARM)
                .build();

        // FCM incoming push notification channel setup.
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            NotificationManager notificationManager = (NotificationManager) getSystemService(NotificationManager.class);
            NotificationChannel channel = new NotificationChannel("message", "message", NotificationManager.IMPORTANCE_HIGH);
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

        // This is the context of the entire package.
        Context context = this;
        Config.setContext(context);
    }
}