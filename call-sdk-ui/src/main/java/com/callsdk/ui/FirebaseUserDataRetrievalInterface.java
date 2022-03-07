package com.callsdk.ui;

public interface FirebaseUserDataRetrievalInterface {

    String getUserName(String firebaseUserId);

    String getUserAvatarURL(String firebaseUserId);

    String getOtherUser();
}
