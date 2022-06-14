package com.callsdk.FirebaseMessagingSenderPack;

import java.util.Map;

public interface FirebaseMessageSenderInterface {

    void sendMessageToFirebase(String otherUserId, Map<String, Object> data);

    void setTokenOnFirebase(String token);

    void setEmailInFirebase(String email);

    void setUidInFirebase(String uid);

    void setUsernameInFirebase(String username);
}