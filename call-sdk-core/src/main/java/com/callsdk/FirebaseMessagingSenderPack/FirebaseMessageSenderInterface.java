package com.callsdk.FirebaseMessagingSenderPack;

import com.callsdk.NotificationPack.Token;

import java.util.Map;

public interface FirebaseMessageSenderInterface {

    void sendMessageToFirebase(String otherUserId, Map<String, Object> data);

    void setTokenOnFirebase(Token token);

    void setEmailInFirebase(String email);

    void setUidInFirebase(String uid);

    void setUsernameInFirebase(String username);
}