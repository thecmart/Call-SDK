package com.callsdk.core.FirebaseMessagingSenderPack;

import java.util.Map;

public interface FirebaseMessageSender {

    void sendMessageToFirebase(String otherUserId, Map<String, Object> data);

    void setTokenOnFirebase(String token);

    void setEmailInFirebase(String email);

    void setUidInFirebase(String uid);

    void setUsernameInFirebase(String username);
}