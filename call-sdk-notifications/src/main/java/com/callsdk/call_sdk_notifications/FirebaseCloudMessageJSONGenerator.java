package com.callsdk.call_sdk_notifications;

import org.json.JSONException;
import org.json.JSONObject;

public class FirebaseCloudMessageJSONGenerator {

    public JSONObject FirebaseCloudMessage(String to, String username) {

        JSONObject notification = new JSONObject();
        JSONObject notificationBody = new JSONObject();

        try {
            notificationBody.put("title", "INCOMING CALL");
            // For some reason, unless the setup here is to have a key "message" with no value,
            // and no key: body with a message, the transmission of the firebase cloud message
            // does not work, or the bringing of the app to the foreground does not work properly.
            notificationBody.put("message", "");

            notification.put("to", to);
            notification.put("notification", notificationBody);

        } catch (JSONException e) {
            e.printStackTrace();
        }

        return notification;
    }
}
