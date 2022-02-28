package com.callsdk.ui;

import java.util.Map;

public interface ActivityMessageInterface {

    void messageFromCallManager(Enum<InternalMessageType> internalMessageTypeEnum, Map<String, Object> map);
}
