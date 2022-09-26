package com.callsdk.call_sdk_notifications;

import com.callsdk.actualCore.CallManager;
import com.callsdk.actualCore.Config;
import com.callsdk.actualCore.Keys;

import java.util.HashMap;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CallNotificationHandler implements com.callsdk.NotificationPack.CallNotificationHandler {

    // This sends the firebase push notifications so that if the other user is offline, they will still get the message that there is an incoming call.
    public void sendNotifications(String usertoken, String userName, String userUid, String callType) {
        FirebaseMessagingRetrofitClient firebaseMessagingRetrofitClient = Client.getClient(Keys.GOOGLE_APIS).create(FirebaseMessagingRetrofitClient.class);
        String email = CallManager.getInstance().getMyCallUserObject().getEmail();

        HashMap pushNotificationPayloadHashmap = new HashMap();
        pushNotificationPayloadHashmap.put("userName", userName);
        pushNotificationPayloadHashmap.put("userUid", userUid);
        pushNotificationPayloadHashmap.put("callType", callType);
        pushNotificationPayloadHashmap.put("email", email);

        FirebaseCloudMessage firebaseCloudMessage = new FirebaseCloudMessage(usertoken);
        firebaseMessagingRetrofitClient.sendNotification(firebaseCloudMessage).enqueue(new Callback<MyResponse>() {
            @Override
            public void onResponse(Call<MyResponse> call, Response<MyResponse> response) {
                if (response.code() == 200) {
                    if (response.body().success != 1) {
                        CallManager.getInstance().sendMessageToActivity(Config.getContext().getString(com.callsdk.call_sdk_core.R.string.failed_colon));
                    }
                    else {
                        // CallManager.getInstance().startRingingAfterSendingNotification(callType);
                    }
                }
            }

            @Override
            public void onFailure(Call<MyResponse> call, Throwable t) {
                String string = t.toString();
                CallManager.getInstance().sendMessageToActivity(Config.getContext().getString(com.callsdk.call_sdk_core.R.string.failed_colon) + string);
            }
        });
    }
}