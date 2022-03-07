package com.callsdk.ui;

import static com.callsdk.ui.Keys.TAG;

import android.os.Build;
import android.util.Log;

public class DummyFirebaseUserInterfaceClass implements FirebaseUserDataRetrievalInterface {

    public  static DummyFirebaseUserInterfaceClass instance;

    public static DummyFirebaseUserInterfaceClass getInstance() {
        if (instance == null) {
            instance = new DummyFirebaseUserInterfaceClass();
        }
        return  instance;
    }

    @Override
    public String getUserName(String firebaseUserId) {

        if (firebaseUserId.equals("qsXTzHJuu5duWFlsmvapTpTHJty1")) {
            return "The CMART 1";
        }
        else if (firebaseUserId.equals("QUHk4Xh9NYafSddpbRRhgkR34ve2")) {
            return "The CMART 2";
        }
        else {
            return null;
        }
    }

    @Override
    public String getUserAvatarURL(String firebaseUserId) {
        return null;
    }

    @Override
    public String getOtherUser() {
        String otherUser;
        if (Build.MODEL.equals("SM-A405FN")) {
            otherUser = "qsXTzHJuu5duWFlsmvapTpTHJty1";
        } else if (Build.MODEL.equals("Nokia G10")) {
            otherUser = "QUHk4Xh9NYafSddpbRRhgkR34ve2";
        } else {
            Log.d(TAG, "onCreate: Model was not in list");
            otherUser = "NO OTHER USER!";
        }
        return otherUser;
    }
}
