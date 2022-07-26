package com.callsdk.call_sdk_notifications;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Vibrator;

import androidx.core.app.NotificationCompat;

import com.callsdk.actualCore.Config;
import com.callsdk.actualCore.Keys;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Objects;

public class MyFireBaseMessagingService extends FirebaseMessagingService {

    NotificationManager mNotificationManager;
    private String VOIP_CHANNEL_ID = Keys.VOIP_CHANNEL_ID;
    private String VOIP_CHANNEL_NAME = Keys.VOIP_CHANNEL_NAME;

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

/*        WebRTCNotificationManager.getInstance(this).triggerNotificationWithBackStack(NotificationDetailsActivity.class,
                "ultra",
                remoteMessage.getNotification().getTitle(),
                remoteMessage.getNotification().getBody(),
                "This notification is from FCM console ",
                NotificationCompat.PRIORITY_HIGH,
                true,
                getResources().getInteger(R.integer.notificationId),
                PendingIntent.FLAG_UPDATE_CURRENT);*/

        // Playing audio upon notification
        Uri notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        Ringtone r = RingtoneManager.getRingtone(getApplicationContext(), notification);
        r.play();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            r.setLooping(false);
        }

        // Vibration
        Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        long[] pattern = {100, 300, 300, 300};
        v.vibrate(pattern, -1);

        // createChannel();

        // int resourceImage = getResources().getIdentifier(remoteMessage.getNotification().getIcon(), "drawable", getPackageName());
        // int resourceImage = R.drawable.icon;

/*        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "CHANNEL_ID");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//            builder.setSmallIcon(R.drawable.icontrans);
            builder.setSmallIcon(resourceImage);
        } else {
//            builder.setSmallIcon(R.drawable.icon_kritikar);
            builder.setSmallIcon(resourceImage);
        }*/


/*        Intent resultIntent = new Intent(this, ConnectActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 1, resultIntent, PendingIntent.FLAG_UPDATE_CURRENT);

        builder.setContentTitle(remoteMessage.getData().get("Title"));
        builder.setContentText(remoteMessage.getData().get("Message"));
        builder.setContentIntent(pendingIntent);
        builder.setStyle(new NotificationCompat.BigTextStyle().bigText(remoteMessage.getData().get("Message")));
        builder.setAutoCancel(true);
        builder.setPriority(Notification.PRIORITY_MAX);*/
        Intent resultIntent = new Intent();
        resultIntent.setClassName("call-sdk-ui", "ConnectActivity");
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 1, resultIntent, PendingIntent.FLAG_UPDATE_CURRENT);

        mNotificationManager =
                (NotificationManager) getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);

        try {
            Intent receiveCallAction = new Intent(this, HeadsUpNotificationActionReceiver.class);
            receiveCallAction.putExtra(Keys.CALL_RESPONSE_ACTION_KEY, Keys.CALL_RECEIVE_ACTION);
            receiveCallAction.putExtra(Keys.OTHER_USER, remoteMessage.getData().get(Keys.USER_UID));
            receiveCallAction.putExtra(Keys.OTHER_USER_NAME, remoteMessage.getData().get(Keys.USER_NAME));
            receiveCallAction.putExtra(Keys.CALL_TYPE, remoteMessage.getData().get(Keys.CALL_TYPE_KEY));
            receiveCallAction.setAction(Keys.RECEIVE_CALL);

            Intent cancelCallAction = new Intent(this, HeadsUpNotificationActionReceiver.class);
            cancelCallAction.putExtra(Keys.CALL_RESPONSE_ACTION_KEY, Keys.CALL_CANCEL_ACTION);
            cancelCallAction.putExtra(Keys.OTHER_USER, remoteMessage.getData().get(Keys.USER_UID));
            cancelCallAction.putExtra(Keys.OTHER_USER_NAME, remoteMessage.getData().get(Keys.USER_NAME));
            cancelCallAction.putExtra(Keys.CALL_TYPE, remoteMessage.getData().get(Keys.CALL_TYPE_KEY));
            cancelCallAction.setAction(Keys.CANCEL_CALL);

            PendingIntent receiveCallPendingIntent = PendingIntent.getBroadcast(this, 1200, receiveCallAction, PendingIntent.FLAG_UPDATE_CURRENT);
            PendingIntent cancelCallPendingIntent = PendingIntent.getBroadcast(this, 1201, cancelCallAction, PendingIntent.FLAG_UPDATE_CURRENT);

            NotificationCompat.Builder notificationBuilder = null;
            String contentTitle = "INCOMING CALL";
            if (remoteMessage.getData() != null) {
                String callType = remoteMessage.getData().get(Keys.CALL_TYPE_KEY);
                if (callType != null) {
                    // TODO must fix the callType numbering issue
                    if (callType.equals("1")) {
                        contentTitle = Config.getContext().getString(R.string.incoming_video_call);
                    }
                    else {
                        contentTitle = Config.getContext().getString(R.string.incoming_voice_call);
                    }
                }

                notificationBuilder = new NotificationCompat.Builder(this, VOIP_CHANNEL_ID)
                        // .setContentText("Alpha")
                        .setContentText(remoteMessage.getData().get("userName"))
                        .setContentTitle(contentTitle)
                        .setSmallIcon(R.drawable.rectangular_rounded_background_green)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setCategory(NotificationCompat.CATEGORY_CALL)
                        .addAction(R.drawable.rectangular_rounded_background_green, Keys.RECEIVE_2_CALL, receiveCallPendingIntent)
                        .addAction(R.drawable.rectangular_rounded_background_red, Keys.CANCEL_2_CALL, cancelCallPendingIntent)
                        .setAutoCancel(true)
                        // .setSound(Uri.parse("android.resource://" + this.getPackageName() + "/" + R.raw.voip_ringtone))
                        .setFullScreenIntent(pendingIntent, true);
            }

            Notification incomingCallNotification = null;
            if (notificationBuilder != null) {
                incomingCallNotification = notificationBuilder.build();
            }
            startForeground(120, incomingCallNotification);
        } catch (Exception e) {
            e.printStackTrace();
        }

/*        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
        {
            String channelId = "Your_channel_id";
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "Channel human readable title",
                    NotificationManager.IMPORTANCE_HIGH);
            mNotificationManager.createNotificationChannel(channel);
            builder.setChannelId(channelId);
        }



// notificationId is a unique int for each notification that you must define
        mNotificationManager.notify(100, builder.build());*/


    }

    /*
Create notification channel if OS version is greater than or equal to Oreo
*/
    public void createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(VOIP_CHANNEL_ID, VOIP_CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription(Keys.CALL_NOTIFICATIONS);
            // channel.setSound(Uri.parse("android.resource://" + this.getPackageName() + "/" + R.raw.voip_ringtone),
            new AudioAttributes.Builder().setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setLegacyStreamType(AudioManager.STREAM_RING)
                    .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION).build();
            Objects.requireNonNull(this.getSystemService(NotificationManager.class)).createNotificationChannel(channel);
        }
    }
}

/*    String title,message;
    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        title=remoteMessage.getData().get("Title");
        message=remoteMessage.getData().get("Message");
        String channelId = "incoming message";
        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(getApplicationContext(), channelId)
                        .setSmallIcon(R.drawable.baseline_android_black_24dp)
                        .setContentTitle(title)
                        .setContentText(message);
        NotificationManager manager = (NotificationManager)getSystemService(Context.NOTIFICATION_SERVICE);
        manager.notify(0, builder.build());
    }*/