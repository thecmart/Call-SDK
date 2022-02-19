package com.callsdk.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

import com.webrtc.call_sdk_ui.R;

class RingingActivity extends AppCompatActivity {

   @Override
   protected void onCreate(Bundle savedInstanceState) {
      super.onCreate(savedInstanceState);
      setContentView(R.layout.activity_ringing);

      ImageButton acceptRequestButton = findViewById(R.id.acceptRequestButton);
      ImageButton declineRequestButton = findViewById(R.id.declineRequestButton);

      acceptRequestButton.setOnClickListener(new View.OnClickListener() {
         @Override
         public void onClick(View view) {
            CallManager.getInstance().acceptCall();
         }
      });

      declineRequestButton.setOnClickListener(new View.OnClickListener() {
         @Override
         public void onClick(View view) {
            CallManager.getInstance().declineCall();
         }
      });
   }
}
