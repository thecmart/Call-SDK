package com.callsdk.ui;

public enum InternalMessageType {
    Call_Accepted,
    Call_Declined,
    Call_Cancelled,
    Remote_Hangup,
    Local_Hangup,
    Disconnect_With_Remote_Error,
    Disconnect_With_Local_Error,
    Start_Call,
    Other_User_Ready,
}
