package com.callsdk.call_sdk_notifications;

import android.app.KeyguardManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.BitmapFactory;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Debug;
import android.os.PowerManager;
import android.os.Vibrator;
import android.provider.Settings;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.callsdk.actualCore.CallManager;
import com.callsdk.actualCore.CallUser;
import com.callsdk.actualCore.Config;
import com.callsdk.actualCore.Keys;
import com.callsdk.ui.RingingActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class MyFireBaseMessagingService extends FirebaseMessagingService {

    private NotificationManagerCompat notificationManagerCompat;
    private String VOIP_CHANNEL_ID = Keys.VOIP_CHANNEL_ID;
    private String VOIP_CHANNEL_NAME = Keys.VOIP_CHANNEL_NAME;
    private Context context;

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

    }
    /*    // createChannel();

        notificationManagerCompat = NotificationManagerCompat.from(Config.getContext());

      *//* WebRTCNotificationManager.getInstance(this).triggerNotificationWithBackStack(NotificationDetailsActivity.class,
                "ultra",
                remoteMessage.getNotification().getTitle(),
                remoteMessage.getNotification().getBody(),
                "This notification is from FCM console ",
                NotificationCompat.PRIORITY_HIGH,
                true,
                getResources().getInteger(R.integer.notificationId),
                PendingIntent.FLAG_UPDATE_CURRENT);*//*


        // Vibration
        Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        long[] pattern = {100, 300, 300, 300};
        v.vibrate(pattern, -1);

                // Playing audio upon notification
        Uri soundUri = Uri.parse("android.resource://" + getApplicationContext().getPackageName() + "/" + R.raw.bell_phone);
        // Uri notificationUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
        Ringtone r = RingtoneManager.getRingtone(getApplicationContext(), soundUri);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            r.setLooping(false);
        }
        r.play();

*//*        Map<String, String> map = remoteMessage.getData();
        String userName = map.get("userName");
        String userId = map.get("userUid");
        String callType = map.get("callType");
        String email = map.get("email");*//*

        RemoteMessage.Notification notification = remoteMessage.getNotification();
        String body = notification.getBody();
        CallManager.getInstance().setOtherUserId(userId);
        CallUser otherUser = new CallUser(userId, userName, email);
        CallManager.getInstance().setOtherCallUser(otherUser);

        Intent intent = new Intent(Config.getContext(), RingingActivity.class);
        intent.putExtra(Keys.OTHER_USER, userName);
        intent.putExtra(Keys.OTHER_USER, userId);
        intent.putExtra(Keys.CALL_TYPE, callType);
        intent.putExtra(Keys.MY_USER_ID, FirebaseAuth.getInstance().getCurrentUser());
        intent.putExtra(Keys.INITIATOR, false);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        // stopForeground(true);
        // TaskStackBuilder taskStackBuilder = TaskStackBuilder.create(Config.getContext());
        // taskStackBuilder.addNextIntentWithParentStack(intent);
        // intent.putExtra("count", "Sample Notification");
        // PendingIntent pendingIntent = taskStackBuilder.getPendingIntent(0, PendingIntent.FLAG_UPDATE_CURRENT);
        PendingIntent pendingIntent = PendingIntent.getActivity(Config.getContext(), 0, intent, 0);

        List<Uri> soundUriList = loadLocalRingtonesUris();
        Uri soundUri = soundUriList.get(3);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(Config.getContext(), "news")
                .setSmallIcon(R.drawable.icon)
                .setLargeIcon(BitmapFactory.decodeResource(Config.getContext().getResources(), R.drawable.icon))
                //.setContentTitle(remoteMessage.getData().get("Title"))
                .setContentTitle("Title")
                .setContentText("Message")
                //.setContentText(remoteMessage.getData().get("Message"))
                .setStyle(new NotificationCompat.BigTextStyle().bigText("INCOMING CALL"))
                .setCategory(NotificationCompat.CATEGORY_CALL)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                //.setContentIntent(pendingIntent)
                .setChannelId("news")
                .setVibrate(new long[] { 1000, 2000, 3000, 4000, 5000 })
                //.setSound(Settings.System.DEFAULT_NOTIFICATION_URI)
                .setSound(soundUri)
                .setAutoCancel(true)
                .setOngoing(true)
                .setFullScreenIntent(pendingIntent, true);

        // Notification incomingCallNotification = builder.build();

        NotificationManagerCompat notificationManagerCompat = NotificationManagerCompat.from(Config.getContext());
        notificationManagerCompat.notify(1, builder.build());

        // startForeground(1, incomingCallNotification);

        // int resourceImage = getResources().getIdentifier(remoteMessage.getNotification().getIcon(), "drawable", getPackageName());
*//*        int resourceImage = R.drawable.icon;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "CHANNEL_ID");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//            builder.setSmallIcon(R.drawable.icontrans);
            builder.setSmallIcon(resourceImage);
        } else {
//            builder.setSmallIcon(R.drawable.icon_kritikar);
            builder.setSmallIcon(resourceImage);
        }*//**//*


*//**//*        Intent resultIntent = new Intent(this, ConnectActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 1, resultIntent, PendingIntent.FLAG_UPDATE_CURRENT);

        builder.setContentTitle(remoteMessage.getData().get("Title"));
        builder.setContentText(remoteMessage.getData().get("Message"));
        builder.setContentIntent(pendingIntent);
        builder.setStyle(new NotificationCompat.BigTextStyle().bigText(remoteMessage.getData().get("Message")));
        builder.setAutoCancel(true);
        builder.setPriority(Notification.PRIORITY_MAX);*//**//*
*//**//*        Intent resultIntent = new Intent();
        resultIntent.setClassName("call-sdk-ui", "ConnectActivity");
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 1, resultIntent, PendingIntent.FLAG_UPDATE_CURRENT);*//**//*

*//**//*        mNotificationManager =
                (NotificationManager) getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);*//**//*

*//**//*        try {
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
            startForeground(120, notificationBuilder.build());
        } catch (Exception e) {
            e.printStackTrace();
        }*//*

    }

    *//*
Create notification channel if OS version is greater than or equal to Oreo
*//*
    public void createChannel() {
        List<Uri> soundUriList = loadLocalRingtonesUris();
        Uri soundUri = soundUriList.get(3);
        // Uri soundUri = Uri.parse(ContentResolver.SCHEME_ANDROID_RESOURCE + "://"+ getApplicationContext().getPackageName() + "/" + R.raw.siren);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .build();

*//*            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .build();*//*

            NotificationChannel channel = new NotificationChannel("news", "news", NotificationManager.IMPORTANCE_HIGH);
            channel.setImportance(NotificationManager.IMPORTANCE_HIGH);
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[] { 1000, 2000, 3000, 4000, 5000 });
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            channel.setDescription(Keys.CALL_NOTIFICATIONS);
            // channel.setSound(soundUri, audioAttributes);
            channel.enableLights(true); channel.enableVibration(true);
            Objects.requireNonNull(this.getSystemService(NotificationManager.class)).createNotificationChannel(channel);
        }
    }

    private List<Uri> loadLocalRingtonesUris() {
        List<Uri> alarms = new ArrayList<>();
        try {
            RingtoneManager ringtoneMgr = new RingtoneManager(getApplicationContext());
            ringtoneMgr.setType(RingtoneManager.TYPE_RINGTONE);

            Cursor alarmsCursor = ringtoneMgr.getCursor();
            int alarmsCount = alarmsCursor.getCount();
            if (alarmsCount == 0 && !alarmsCursor.moveToFirst()) {
                alarmsCursor.close();
                return null;
            }

            while (!alarmsCursor.isAfterLast() && alarmsCursor.moveToNext()) {
                int currentPosition = alarmsCursor.getPosition();
                alarms.add(ringtoneMgr.getRingtoneUri(currentPosition));
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return alarms;
    }*/
}