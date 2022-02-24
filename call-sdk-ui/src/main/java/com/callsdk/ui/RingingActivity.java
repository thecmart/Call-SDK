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

import java.util.concurrent.TimeUnit;

import firestream.chat.namespace.Fire;

public class RingingActivity extends AppCompatActivity implements ActivityMessageInterface, CallDelegate {

   String otherUserId;
   Integer callType;
   Boolean initiator;
   TextView timeTextView;
   Long timeoutTime;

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

      timeTextView = findViewById(R.id.timeTextView);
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
            intent.putExtra(Keys.HANGUP, Keys.CALL_CANCELLED_LOCALLY);
            startActivity(intent);
         }
      });

      cancelDialingButton.setOnClickListener(new View.OnClickListener() {
         @Override
         public void onClick(View view) {
            CallManager.getInstance().localHangupTriggered();

            Intent intent = new Intent(RingingActivity.this, ConnectActivity.class);
            intent.putExtra(Keys.HANGUP, Keys.CALL_CANCELLED_LOCALLY);
            startActivity(intent);
         }
      });

      startTimer();
   }

   @Override
   public void messageFromCallManager(String message) {
      if (message.equals(Keys.CALL_REMOTELY_ACCEPTED)) {
         onCallRemotelyAccepted();
      }
      else if (message.equals(Keys.CALL_REMOTELY_DECLINED)) {
         Intent intent = new Intent(RingingActivity.this, ConnectActivity.class);
         intent.putExtra(Keys.HANGUP, Keys.CALL_REMOTELY_DECLINED);
         startActivity(intent);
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

   private void startTimer() {
      long displayMinutes=0;
      long starttime=System.currentTimeMillis();
      try {
         TimeUnit.SECONDS.sleep(1);
      } catch (InterruptedException e) {
         e.printStackTrace();
      }
      long timepassed=System.currentTimeMillis()-starttime;
      long secondspassed=timepassed/1000;
      if(secondspassed==60)
      {
         secondspassed=0;
         starttime=System.currentTimeMillis();
      }
      if((secondspassed%60)==0) {
         displayMinutes++;
      }
      String time = displayMinutes + " : " + secondspassed;
      timeTextView.setText(time);

      if (displayMinutes >= timeoutTime) {
         CallManager.getInstance().localHangupTriggered();

         Intent intent = new Intent(RingingActivity.this, ConnectActivity.class);
         intent.putExtra(Keys.HANGUP, getString(R.string.call_timed_out));
         startActivity(intent);
      }
   }

    @Override
    public SurfaceViewWrapper getLocalVideoView() {
        return null;
    }

    @Override
    public SurfaceViewWrapper getRemoteVideoView() {
        return null;
    }

    @Override
    public void endCall(String remoteOrLocal) {
       // NOT USED HERE!
/*        Intent intent = new Intent(RingingActivity.this, ConnectActivity.class);
        intent.putExtra(Keys.HANGUP, Keys.CALL_CANCELLED_REMOTELY);
        startActivity(intent);*/
    }
}
