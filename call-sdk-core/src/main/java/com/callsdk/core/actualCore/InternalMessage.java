package com.callsdk.core.actualCore;

public enum InternalMessage {

    // These are all of the internal message types.
    Call_Accepted,
    Call_Declined,
    Call_Declined_User_Busy,
    Call_Cancelled,
    Remote_Hangup,
    Local_Hangup,
    Disconnect_With_Remote_Error,
    Disconnect_With_Local_Error,
    Start_Call,
    Other_User_Ready,
    Request_To_Switch_To_Video_Call,
    Request_To_Video_Call_Denied,
    Request_To_Video_Call_Cancelled,
    Start_Ringing_After_Sending_Notification,
    Display_Toast,
    Connection_Failure,
    Login,
    Logout
}