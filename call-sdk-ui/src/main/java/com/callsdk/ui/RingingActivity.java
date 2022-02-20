package com.callsdk.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

import com.webrtc.call_sdk_ui.R;

import firestream.chat.namespace.Fire;

public class RingingActivity extends AppCompatActivity implements ActivityMessageInterface {

   String otherUserId;
   Integer callType;
   Boolean initiator;

   @Override
   protected void onCreate(Bundle savedInstanceState) {
      super.onCreate(savedInstanceState);
      setContentView(R.layout.activity_ringing);

      CallManager.getInstance().setCurrentActivity(this);

      ImageButton acceptRequestButton = findViewById(R.id.acceptRequestButton);
      ImageButton declineRequestButton = findViewById(R.id.declineRequestButton);
      Intent intent = getIntent();
      String otherUserId = intent.getStringExtra(Keys.OTHER_USER);
      this.otherUserId = otherUserId;
      // This used to be an integer in the initiator class.
      Integer callType = Integer.valueOf(intent.getIntExtra(Keys.CALL_TYPE, 1));
      this.callType = callType;
      Boolean initiator = intent.getBooleanExtra(Keys.INITIATOR, true);
      this.initiator = initiator;

      acceptRequestButton.setOnClickListener(new View.OnClickListener() {
         @Override
         public void onClick(View view) {
            CallManager.getInstance().acceptCall();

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

            Intent intent = new Intent(RingingActivity.this, ConnectActivity.class);
            intent.putExtra(Keys.HANGUP, Keys.CALL_REMOTELY_DECLINED);
            startActivity(intent);
         }
      });
   }

   @Override
   public void messageFromCallManager(String message) {
      if (message.equals(Keys.CALL_REMOTELY_ACCEPTED)) {
         onCallRemotelyAccepted();
      }
   }

   public void onCallRemotelyAccepted() {
      // Write connecting... here.
   }

   @Override
   public void disconnectWithErrorMessage(String message) {
      // NOT USED HERE!
   }

   @Override
   public void requestToStartCallReceived(String otherUserId, Integer callType) {
      // NOT USED HERE!
   }

   @Override
   public void onOtherUserReadyMessageReceived() {
      Log.d(Keys.TAG, "Other user ready message received");
      initiator = true;
      Intent intent = new Intent(RingingActivity.this, CallActivity.class);
      intent.putExtra(Keys.CALL_TYPE, callType);
      intent.putExtra(Keys.INITIATOR, initiator);
      intent.putExtra(Keys.MY_USER_ID, Fire.stream().currentUserId());
      intent.putExtra(Keys.OTHER_USER, otherUserId);
      startActivity(intent);
   }
}
