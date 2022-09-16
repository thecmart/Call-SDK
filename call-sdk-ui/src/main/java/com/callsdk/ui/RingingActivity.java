package com.callsdk.ui;

import android.app.NotificationManager;
import android.app.Service;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.callsdk.actualCore.ActivityMessageReceiver;
import com.callsdk.actualCore.CallDelegate;
import com.callsdk.actualCore.CallManager;
import com.callsdk.actualCore.Config;
import com.callsdk.actualCore.InternalMessage;
import com.callsdk.actualCore.Keys;
import com.callsdk.actualUI.SurfaceViewWrapper;
import com.callsdk.call_sdk_ui.R;

import java.util.Map;

import firestream.chat.namespace.Fire;

public class RingingActivity extends AppCompatActivity implements ActivityMessageReceiver, CallDelegate {

   protected String otherUserId;
   protected Integer callType;
   protected Boolean initiator;
   protected TextView timeTextView;
   protected long timeoutTime;
   protected CountUpTimer timer;

   @Override
   protected void onCreate(Bundle savedInstanceState) {
      super.onCreate(savedInstanceState);
      setContentView(R.layout.activity_ringing);

      CallManager.getInstance().setCurrentActivity(this);
      // Check to see if I can do this without the call delegate.
      CallManager.getInstance().setCallDelegate(this);

      NotificationManager mNotificationManager = (NotificationManager)
              getSystemService(NOTIFICATION_SERVICE);
      mNotificationManager.cancelAll();

      Intent i = new Intent(this, Service.class);
      i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
      i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
/*      if(MyFirebaseMessagingService.activity != null) {
         MyFirebaseMessagingService.activity.finish();
      }*/
      this.stopService(i);

      // getApplicationContext().stopService(Intent(this, MyFireBaseMessagingService.class));

      ImageButton acceptRequestButton = findViewById(R.id.acceptRequestButton);
      ImageButton declineRequestButton = findViewById(R.id.decline_call_button);
      ImageButton cancelDialingButton = findViewById(R.id.cancel_call_button);
      TextView requestVideoCallText = findViewById(R.id.requestVideoCallText);
      ConstraintLayout receiverLayout = findViewById(R.id.layout_accept_or_decline);
      ConstraintLayout senderLayout = findViewById(R.id.constraint_layout_cancel_dialing);
      TextView usernameTextView = findViewById(R.id.usernameTextView);

      // This is how long the ringing goes on for before the call is dropped.
      timeTextView = findViewById(R.id.time_Text_View);
      timeoutTime = Config.getInstance().getRingTimeoutTime();

      // Here we take all of the data from the intent and from the Call Manager

      // WHY THE FUCK IS THIS NOT WORKING!?!?!?!?!?
/*      if (CallManager.getInstance().getOtherCallUser() == null) {
         finish();
      }*/

      this.otherUserId = CallManager.getInstance().getOtherCallUser().getUid();
      Intent intent = getIntent();
      Integer callType = Integer.valueOf(intent.getIntExtra(Keys.CALL_TYPE, 1));
      this.callType = callType;
      Boolean initiator = intent.getBooleanExtra(Keys.INITIATOR, true);
      this.initiator = initiator;
      usernameTextView.setText(CallManager.getInstance().getOtherCallUser().getUsername());

      // There are different views based on if you are the one making the call or the one receiving it.
      if (initiator) {
         requestVideoCallText.setText(getString(R.string.calling));
         receiverLayout.setVisibility(View.GONE);
      } else {
         requestVideoCallText.setText(getString(R.string.incoming_call));
         senderLayout.setVisibility(View.GONE);
      }

      // The other user's data is added to the screen here
/*      if (otherUserId != null) {
         FirebaseUserDataRetrievalInterface firebaseUserDataRetrievalInterface = Config.getFirebaseUserDataRetrievalInterface();
         String otherUserName = firebaseUserDataRetrievalInterface.getUserName(otherUserId);
         usernameTextView.setText(otherUserName);
      }*/

      // Now the buttons are added.
      acceptRequestButton.setOnClickListener(view -> {
         CallManager.getInstance().acceptCall();
         timer.cancel();
         Boolean initiator1 = false;
         Intent intent1 = new Intent(RingingActivity.this, CallActivity.class);
         // Call Type 1 means it is a video call, 2 would mean an audio call. I hardcoded this as a 1 just to make the call work for now.
         intent1.putExtra(Keys.CALL_TYPE, callType);
         intent1.putExtra(Keys.INITIATOR, initiator1);
         intent1.putExtra(Keys.MY_USER_ID, Fire.stream().currentUserId());
         intent1.putExtra(Keys.OTHER_USER, otherUserId);
         Log.d(Keys.TAG, getString(R.string.start_call_receiver_triggered));
         startActivity(intent1);
         finish();

/*            CallSetupData.callSetupData.setCallType(callType);
         CallSetupData.callSetupData.setInitiator(initiator);
         CallSetupData.callSetupData.setMyUserUid(Fire.stream().currentUserId());
         CallSetupData.callSetupData.setOtherUserUid(otherUserId);
         // Should this be start call as receiver?
         CallSetupData.callSetupData.setMessageKey(Keys.START_CALL);
         */
      });

      declineRequestButton.setOnClickListener(view -> {
         CallManager.getInstance().declineCall();
         timer.cancel();
         displayCallEndedMessage(getString(R.string.call_locally_declined));
/*            Intent intent = new Intent(RingingActivity.this, Config.getConnectActivity());
         intent.putExtra(Keys.HANGUP, Keys.CALL_DECLINED_LOCALLY);
         startActivity(intent);*/
         // Todo: Need to add message of call fail!
      });

      // This button is visible if you are the one who has made the call. You can request for a call.
      cancelDialingButton.setOnClickListener(view -> {
         CallManager.getInstance().cancelCall();
         timer.cancel();
         displayCallEndedMessage(getString(R.string.call_cancelled_by_you));
/*            Intent intent = new Intent(RingingActivity.this, Config.getConnectActivity());
         intent.putExtra(Keys.HANGUP, Keys.CALL_CANCELLED_LOCALLY);
         startActivity(intent);*/
         // Todo: Need to add message of call fail!
      });

      // We start the timer for the ringing here.
      timer = new CountUpTimer(timeoutTime) {
         public void onTick(String time) {
            timeTextView.setText(time);
         }

         @Override
         public void onTimerFinished() {
            CallManager.getInstance().localHangupTriggered();
            timer.cancel();
            displayCallEndedMessage(getString(R.string.call_timed_out));
/*            Intent intent = new Intent(RingingActivity.this, Config.getConnectActivity());
            intent.putExtra(Keys.HANGUP, Keys.CALL_TIMEOUT);
            startActivity(intent);*/
            // Todo: Need to add message of call fail!
         }
      };

      timer.start();
   }

   // Here the messages from the CallManager are processed.
   @Override
   public void messageFromCallManager(InternalMessage internalMessageEnum, Map<String, Object> map) {
      if (internalMessageEnum == InternalMessage.Call_Accepted) {
         timer.cancel();
         onCallRemotelyAccepted();
      }
      else if (internalMessageEnum == InternalMessage.Call_Declined) {
         timer.cancel();
         displayCallEndedMessage(getString(R.string.call_remotely_declined));
/*         Intent intent = new Intent(RingingActivity.this, Config.getConnectActivity());
         intent.putExtra(Keys.HANGUP, Keys.CALL_DECLINED_REMOTELY);
         startActivity(intent);*/

         // Todo: Need to add message of call fail!
         finish();
      }
      else if (internalMessageEnum == InternalMessage.Call_Cancelled) {
         timer.cancel();
         displayCallEndedMessage(getString(R.string.call_cancelled_by_other_user));
/*         Intent intent = new Intent(RingingActivity.this, Config.getConnectActivity());
         intent.putExtra(Keys.HANGUP, Keys.CALL_CANCELLED_REMOTELY);
         timer.cancel();
         startActivity(intent);*/

         // Todo: Need to add message of call fail!
         finish();
      }
      else if (internalMessageEnum == InternalMessage.Other_User_Ready) {
         Log.d(Keys.TAG, getString(R.string.other_user_ready));
         timer.cancel();
         initiator = true;
         Intent intent = new Intent(RingingActivity.this, CallActivity.class);
         intent.putExtra(Keys.CALL_TYPE, callType);
         intent.putExtra(Keys.INITIATOR, initiator);
         intent.putExtra(Keys.MY_USER_ID, Fire.stream().currentUserId());
         intent.putExtra(Keys.OTHER_USER, otherUserId);
         startActivity(intent);
         finish();
      }
      else if (internalMessageEnum == InternalMessage.Call_Declined_User_Busy) {
         displayCallEndedMessage(getString(R.string.call_declined_user_busy));
      }
   }

   // If there is some time delay between a call being accepted and the activity being switched to the
   // CallActivity, this method can be used to change the text to "Connecting....." if need be.
   protected void onCallRemotelyAccepted() {
      // Write connecting... here.
   }

   protected void displayCallEndedMessage(String message) {

      new AlertDialog.Builder(this)
              .setTitle(getText(R.string.call_ended))
              .setMessage(message)
              .setCancelable(false)
              .setNeutralButton(R.string.hangup,
                      new DialogInterface.OnClickListener() {
                         @Override
                         public void onClick(DialogInterface dialog, int id) {
                            finish();
                         }
                      })
              .create()
              .show();
   }

   // Try to remove these and see if it still works.
   @Override
    public SurfaceViewWrapper getSmallVideoView() {
        return null;
    }

    @Override
    public SurfaceViewWrapper getLargeVideoView() {
        return null;
    }

}
