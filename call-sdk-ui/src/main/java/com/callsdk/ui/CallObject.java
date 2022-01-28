package com.callsdk.ui;

import android.net.Uri;

public class CallObject {

    public Integer callType;
    public String roomId;
    public Uri uri;
    public Boolean videoCall;
    public Integer callDuration;
    public Boolean initiator;

    public CallObject (Integer callType, String roomId, Uri uri, Boolean videoCall, Boolean initiator) {

        this.callType = callType;
        this.roomId = roomId;
        this.uri = uri;
        this.videoCall = videoCall;
        this.initiator = initiator;
        // Need to add a call timer staring when it is initialised.
    }
}
