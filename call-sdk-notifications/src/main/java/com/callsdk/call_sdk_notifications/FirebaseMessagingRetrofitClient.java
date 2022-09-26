package com.callsdk.call_sdk_notifications;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface FirebaseMessagingRetrofitClient {
    @Headers(
            {
                    "Content-Type:application/json",
                    "Authorization:key=AAAA2vKXx28:APA91bFzEe1Se4Vz2Yg2mNTrqTPj8sAOuatIaqd38kCUhnKaZ99hvyXXAO8CVdGEDRMnfwXEsWhdjFAT8kG5_9eC8OKJcNZzyZAu0pYQBacZi29CDcJIid9r7I0yyQeCybn5WWfcSUya"// Your server key refer to video for finding your server key
            }
    )

    @POST("fcm/send")
    Call<MyResponse> sendNotification(@Body FirebaseCloudMessage body);

}