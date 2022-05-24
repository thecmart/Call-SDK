package com.callsdk.ui.FirebasePack;

public interface FirebaseUserDataRetrievalInterface {

    // This is the interface that will force a user to provide a database of users, where one can
    // receive a user's name and URL to their avatar by sending in a firebase user ID. The getOtherUser()
    // method is here just so that one phone can get the user ID from the other phone so that you can test calls.
    String getUserName(String firebaseUserId);

    String getUserAvatarURL(String firebaseUserId);

    String getOtherUser();
}
