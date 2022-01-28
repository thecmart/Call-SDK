package com.callsdk.ui;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import com.webrtc.call_sdk_ui.R;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_screen);
        Button buttonVideoCall = findViewById(R.id.video_call_button);
        Button buttonAudioCall = findViewById(R.id.audio_call_button);

        buttonVideoCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(MainActivity.this, NewCallActivity.class);
                i.putExtra(getString(R.string.call_type), 1);
                startActivity(i);
            }
        });

        buttonAudioCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(MainActivity.this, NewCallActivity.class);
                i.putExtra(getString(R.string.call_type), 2);
                startActivity(i);
            }
        });
    }

    public View getMainCameraView() {
        return null;
    }
}