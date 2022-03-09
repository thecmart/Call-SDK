package com.webRTC.webrtc_new;

import android.app.Application;

import com.callsdk.ui.Config;
import com.callsdk.ui.DummyFirebaseUserInterfaceClass;
import com.google.firebase.FirebaseApp;

import firestream.chat.namespace.Fire;
import firestream.chat.realtime.RealtimeService;

public class MainApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        FirebaseApp.initializeApp(this);
        Fire.stream().initialize(this, new RealtimeService());
        Fire.stream().getConfig().deleteMessagesOnReceipt = false;
        Config.getInstance();
        Config.setTimeoutTime(12000);
        Config.setFirebaseUserDataRetrievalInterface(DummyFirebaseUserInterfaceClass.getInstance());
        Config.setDefaultProfilePlaceholder(R.drawable.icn_100_profile);
    }
}