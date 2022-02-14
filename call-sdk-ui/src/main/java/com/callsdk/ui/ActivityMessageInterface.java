package com.callsdk.ui;

public interface ActivityMessageInterface {

    void messageFromCallManager(String message);
    void disconnectWithErrorMessage(String message);
}
