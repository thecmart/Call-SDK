package com.callsdk.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.webrtc.call_sdk_ui.R;

public class NewCallActivity extends AppCompatActivity {

    // Why do we need the AppCompatActivity again?

    FragmentManager fm;
    FragmentTransaction transaction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.new_activity_call);

        Intent i = getIntent();
        Integer callType = i.getIntExtra(getString(R.string.call_type), 3);

        fm = getSupportFragmentManager();
        transaction = fm.beginTransaction();

        switch (callType) {
            case 1:
                Fragment videoCallFragment = new VideoCallFragment();
                transaction.replace(R.id.call_variant_fragment, videoCallFragment);
                transaction.commit();
                break;
            case 2:
                Fragment audioCallFragment = new AudioCallFragment();
                transaction.replace(R.id.call_variant_fragment, audioCallFragment);
                transaction.commit();
                break;
            case 3:
                Toast.makeText(this, getString(R.string.internal_error), Toast.LENGTH_LONG).show();
                break;
        }
    }

    public void switchToVideoCall() {
        Fragment videoCallFragment = new VideoCallFragment();
        transaction.replace(R.id.call_variant_fragment, videoCallFragment);
        transaction.commit();
    }
}
