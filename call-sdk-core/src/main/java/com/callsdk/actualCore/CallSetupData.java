package com.callsdk.actualCore;

public class CallSetupData {

    private String otherUserUid;
    private String myUserUid;
    private Integer callType;
    private Boolean initiator;
    private String messageKey;
    public static CallSetupData callSetupData = new CallSetupData();

    public CallSetupData getCallSetupData() {
        return callSetupData;
    }



    public String getOtherUserUid() {
        return otherUserUid;
    }

    public void setOtherUserUid(String otherUserUid) {
        this.otherUserUid = otherUserUid;
    }

    public String getMyUserUid() {
        return myUserUid;
    }

    public void setMyUserUid(String myUserUid) {
        this.myUserUid = myUserUid;
    }

    public Integer getCallType() {
        return callType;
    }

    public void setCallType(Integer callType) {
        this.callType = callType;
    }

    public Boolean getInitiator() {
        return initiator;
    }

    public void setInitiator(Boolean initiator) {
        this.initiator = initiator;
    }

    public String getMessageKey() {
        return messageKey;
    }

    public void setMessageKey(String messageKey) {
        this.messageKey = messageKey;
    }




}
