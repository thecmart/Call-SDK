package com.callsdk.call_sdk_notifications;

import com.callsdk.NotificationPack.CallNotificationHandlerInterface;
import com.callsdk.actualCore.CallManager;
import com.callsdk.actualCore.Config;
import com.callsdk.actualCore.Keys;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CallNotificationHandler implements CallNotificationHandlerInterface {

    public void sendNotifications(String usertoken, String userName, String userUid, String callType) {
        APIService apiService = Client.getClient(Keys.GOOGLE_APIS).create(APIService.class);
        IncomingCallData incomingCallData = new IncomingCallData(userName, userUid, callType);
        NotificationSender sender = new NotificationSender(incomingCallData, usertoken);
        apiService.sendNotifcation(sender).enqueue(new Callback<MyResponse>() {
            @Override
            public void onResponse(Call<MyResponse> call, Response<MyResponse> response) {
                if (response.code() == 200) {
                    if (response.body().success != 1) {
                        CallManager.getInstance().sendMessageToActivity(Config.getContext().getString(com.callsdk.call_sdk_core.R.string.failed_colon));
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
