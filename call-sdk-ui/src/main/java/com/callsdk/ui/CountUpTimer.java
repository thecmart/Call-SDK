package com.callsdk.ui;

import android.os.CountDownTimer;

public abstract class CountUpTimer extends CountDownTimer {
    private static final long INTERVAL_MS = 1000;
    private final long duration;
    private int minute = 0;

    protected CountUpTimer(long durationMs) {
        super(durationMs, INTERVAL_MS);
        this.duration = durationMs;
    }

    public abstract void onTick(String time);

    public abstract void onTimerFinished();

    @Override
    public void onTick(long msUntilFinished) {
        String time;
        int seconds = (int) ((duration - msUntilFinished) / 1000);
        double minuteFraction = (seconds / 60);
        double minutes = Math.floor(minuteFraction);
        double second = seconds - (minutes  * 60);
        int intSecond = (int) second;
        int intMinutes = (int) minutes;

        if (second < 10) {
            time = minute + " : 0" + second;
        }
        else {
            time = minute + " : " + second;
        }
        onTick(time);
    }

    @Override
    public void onFinish() {
        onTimerFinished();
        // onTick(duration / 1000);
    }
}
