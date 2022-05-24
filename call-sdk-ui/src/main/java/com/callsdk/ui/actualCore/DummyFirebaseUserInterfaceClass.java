package com.callsdk.ui.actualCore;

import static com.callsdk.ui.actualCore.Keys.TAG;

import android.os.Build;
import android.util.Log;

import com.callsdk.ui.FirebasePack.FirebaseUserDataRetrievalInterface;

public class DummyFirebaseUserInterfaceClass implements FirebaseUserDataRetrievalInterface {

    // This class is used in place of the actual database of a user who is using the app.
    // The methods here return a user "Name" for oneself and of the other user as well as the user
    // UID of the other user for the purposes of testing. Ben, you will have to put your own phones
    // into here in order to test the app yourself. I haven't added anything for the avatars.

    public static DummyFirebaseUserInterfaceClass instance;

    public static DummyFirebaseUserInterfaceClass getInstance() {
        if (instance == null) {
            instance = new DummyFirebaseUserInterfaceClass();
        }
        return  instance;
    }

    @Override
    public String getUserName(String firebaseUserId) {

        // Ben, you need to add your phones and your usernames here and below where it says getOtherUser()
        // so that you can test the app on both of your phones.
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
