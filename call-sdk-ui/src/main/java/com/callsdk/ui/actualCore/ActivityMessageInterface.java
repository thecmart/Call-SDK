package com.callsdk.ui.actualCore;

import java.util.Map;

public interface ActivityMessageInterface {

    // This is the interface between the CallManager and whatever activity is currently active.
    // The messages are processed by the activity according to what type they are.
    // The message may or may not be null.
    void messageFromCallManager(Enum<InternalMessageType> internalMessageTypeEnum, Map<String, Object> map);
}