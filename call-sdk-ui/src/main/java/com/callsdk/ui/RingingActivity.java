package com.callsdk.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.webrtc.call_sdk_ui.R;

import java.util.Map;

import firestream.chat.namespace.Fire;

public class RingingActivity extends AppCompatActivity implements ActivityMessageInterface, CallDelegate {

   String otherUserId;
   Integer callType;
   Boolean initiator;
   TextView timeTextView;
   long timeoutTime;
   CountUpTimer timer;

   @Override
   protected void onCreate(Bundle savedInstanceState) {
      super.onCreate(savedInstanceState);
      setContentView(R.layout.activity_ringing);

      CallManager.getInstance().setCurrentActivity(this);
      CallManager.getInstance().setCallDelegate(this);

      ImageButton acceptRequestButton = findViewById(R.id.acceptRequestButton);
      ImageButton declineRequestButton = findViewById(R.id.decline_call_button);
      ImageButton cancelDialingButton = findViewById(R.id.cancel_call_button);
      TextView requestVideoCallText = findViewById(R.id.requestVideoCallText);
      ConstraintLayout receiverLayout = findViewById(R.id.layout_accept_or_decline);
      ConstraintLayout senderLayout = findViewById(R.id.constraint_layout_cancel_dialing);
      TextView usernameTextView = findViewById(R.id.usernameTextView);

      timeTextView = findViewById(R.id.time_Text_View);
      timeoutTime = Keys.TIMEOUT_TIME;

      Intent intent = getIntent();
      String otherUserId = intent.getStringExtra(Keys.OTHER_USER);
      this.otherUserId = otherUserId;
      // This used to be an integer in the initiator class.
      Integer callType = Integer.valueOf(intent.getIntExtra(Keys.CALL_TYPE, 1));
      this.callType = callType;
      Boolean initiator = intent.getBooleanExtra(Keys.INITIATOR, true);
      this.initiator = initiator;

      if (initiator) {
         requestVideoCallText.setText(getString(R.string.calling));
         receiverLayout.setVisibility(View.GONE);
      } else {
         requestVideoCallText.setText(getString(R.string.incoming_call));
         senderLayout.setVisibility(View.GONE);
      }

      if (otherUserId != null) {
         FirebaseUserDataRetrievalInterface firebaseUserDataRetrievalInterface = Config.getFirebaseUserDataRetrievalInterface();
         String otherUserName = firebaseUserDataRetrievalInterface.getUserName(otherUserId);
         usernameTextView.setText(otherUserName);
      }

      acceptRequestButton.setOnClickListener(new View.OnClickListener() {
         @Override
         public void onClick(View view) {
            CallManager.getInstance().acceptCall();
            timer.cancel();
            Boolean initiator = false;
             Intent intent = new Intent(RingingActivity.this, CallActivity.class);
             // Call Type 1 means it is a video call, 2 would mean an audio call. I hardcoded this as a 1 just to make the call work for now.
             intent.putExtra(Keys.CALL_TYPE, callType);
             intent.putExtra(Keys.INITIATOR, initiator);
             intent.putExtra(Keys.MY_USER_ID, Fire.stream().currentUserId());
             intent.putExtra(Keys.OTHER_USER, otherUserId);
             Log.d(Keys.TAG, "start call as receiver triggered" );
             startActivity(intent);
         }
      });

      declineRequestButton.setOnClickListener(new View.OnClickListener() {
         @Override
         public void onClick(View view) {
            CallManager.getInstance().declineCall();
            timer.cancel();
            Intent intent = new Intent(RingingActivity.this, ConnectActivity.class);
            intent.putExtra(Keys.HANGUP, Keys.CALL_DECLINED_LOCALLY);
            startActivity(intent);
         }
      });

      cancelDialingButton.setOnClickListener(new View.OnClickListener() {
         @Override
         public void onClick(View view) {
            CallManager.getInstance().cancelCall();
            timer.cancel();
            Intent intent = new Intent(RingingActivity.this, ConnectActivity.class);
            intent.putExtra(Keys.HANGUP, Keys.CALL_CANCELLED_LOCALLY);
            startActivity(intent);
         }
      });
      timer = new CountUpTimer(timeoutTime) {
         public void onTick(String time) {
            timeTextView.setText(time);
         }

         @Override
         public void onTimerFinished() {
            CallManager.getInstance().localHangupTriggered();
            timer.cancel();
            Intent intent = new Intent(RingingActivity.this, ConnectActivity.class);
            intent.putExtra(Keys.HANGUP, Keys.CALL_TIMEOUT);
            startActivity(intent);
         }
      };

      timer.start();
   }

   @Override
   public void messageFromCallManager(Enum<InternalMessageType> internalMessageTypeEnum, Map<String, Object> map) {
      if (internalMessageTypeEnum == InternalMessageType.Call_Accepted) {
         timer.cancel();
         onCallRemotelyAccepted();
      }
      else if (internalMessageTypeEnum == InternalMessageType.Call_Declined) {
         timer.cancel();
         Intent intent = new Intent(RingingActivity.this, ConnectActivity.class);
         intent.putExtra(Keys.HANGUP, Keys.CALL_DECLINED_REMOTELY);
         startActivity(intent);
      }
      else if (internalMessageTypeEnum == InternalMessageType.Call_Cancelled) {
         Intent intent = new Intent(RingingActivity.this, ConnectActivity.class);
         intent.putExtra(Keys.HANGUP, Keys.CALL_CANCELLED_REMOTELY);
         timer.cancel();
         startActivity(intent);
      }
      else if (internalMessageTypeEnum == InternalMessageType.Other_User_Ready) {
         Log.d(Keys.TAG, "Other user ready message received");
         timer.cancel();
         initiator = true;
         Intent intent = new Intent(RingingActivity.this, CallActivity.class);
         intent.putExtra(Keys.CALL_TYPE, callType);
         intent.putExtra(Keys.INITIATOR, initiator);
         intent.putExtra(Keys.MY_USER_ID, Fire.stream().currentUserId());
         intent.putExtra(Keys.OTHER_USER, otherUserId);
         startActivity(intent);
      }
   }

   public void onCallRemotelyAccepted() {
      // Write connecting... here.
   }

   @Override
    public SurfaceViewWrapper getLocalVideoView() {
        return null;
    }

    @Override
    public SurfaceViewWrapper getRemoteVideoView() {
        return null;
    }

}
