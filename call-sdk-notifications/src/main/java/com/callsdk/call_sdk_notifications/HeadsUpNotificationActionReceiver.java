package com.callsdk.call_sdk_notifications;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import com.callsdk.actualCore.Keys;

public class HeadsUpNotificationActionReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null && intent.getExtras() != null) {
            String action = intent.getStringExtra(Keys.CALL_RESPONSE_ACTION_KEY);
            Bundle data = intent.getBundleExtra(Keys.FCM_DATA_KEY);

            if (action != null) {
                try {
                    performClickAction(context, action, data);
                } catch (ClassNotFoundException e) {
                    e.printStackTrace();
                }
            }

            // Close the notification after the click action is performed.

            Intent it = new Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS);
            context.sendBroadcast(it);
            context.stopService(new Intent(context, MyFireBaseMessagingService.class));
        }
    }

    private void performClickAction(Context context, String action, Bundle data) throws ClassNotFoundException {
        if (action.equals(Keys.CALL_RECEIVE_ACTION) && data != null && data.get(Keys.TYPE).equals(Keys.VOIP)) {
            Intent openIntent = new Intent();
            openIntent.setClassName("call-sdk-ui", "CallActivity");
            // openIntent = new Intent(context, CallActivity.class);
            openIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(openIntent);
        } else if (action.equals(Keys.CALL_RECEIVE_ACTION) && data != null && data.get(Keys.TYPE).equals(Keys.VIDEO)) {
            Intent openIntent = new Intent();
            openIntent.setClassName("call-sdk-ui", "CallActivity");
            // openIntent = new Intent(context, CallActivity.class);
            openIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(openIntent);
        } else if (action.equals(Keys.CALL_CANCEL_ACTION)) {
            context.stopService(new Intent(context, MyFireBaseMessagingService.class));
            Intent it = new Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS);
            context.sendBroadcast(it);
        }
    }
}