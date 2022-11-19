package com.callsdk.call_sdk_notifications;

import static com.callsdk.core.actualCore.Keys.TAG;

import android.util.Log;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.callsdk.core.actualCore.CallManager;
import com.callsdk.core.actualCore.Config;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class CallNotificationHandler implements com.callsdk.core.NotificationPack.CallNotificationHandler {

    final private String FCM_API = "https://fcm.googleapis.com/fcm/send";
    final private String serverKey = "key=" + Config.getServerKey();
    final private String contentType = "application/json";

    // This sends the firebase push notifications so that if the other user is offline, they will still get the message that there is an incoming call.
    public void sendNotifications(String usertoken, String userName, String userUid, String callType) {

        FirebaseCloudMessageJSONGenerator firebaseCloudMessageJSONGenerator = new FirebaseCloudMessageJSONGenerator();
        JSONObject firebaseCloudMessageJSON = firebaseCloudMessageJSONGenerator.FirebaseCloudMessage(usertoken, userName);

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST,FCM_API, firebaseCloudMessageJSON, new com.android.volley.Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                Log.i(TAG, "onResponse: " + response.toString());
            }
        }, new com.android.volley.Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.i(TAG, "onErrorResponse: Didn't work");
                CallManager.getInstance().sendMessageToActivity("FCM Failed: " + error.getMessage());
            }
        }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("Authorization", serverKey);
                params.put("Content-Type", contentType);
                return params;
            }
        };

        FCMSenderSingleton.getInstance(Config.getContext()).addToRequestQueue(jsonObjectRequest);

    }
}