package com.callsdk.core.actualCore;

public class CallUser {

    protected String uid;
    protected String username;
    protected String email;

    public CallUser (String uid, String username, String email) {
        setUid(uid);
        setUsername(username);
        setEmail(email);
    }

    public CallUser () {

    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

}
