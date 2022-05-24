package com.callsdk.ui.actualUI;

import android.os.CountDownTimer;

public abstract class CountUpTimer extends CountDownTimer {
    private static final long INTERVAL_MS = 1000;
    private final long duration;
    private int minute = 0;

    // This class is a variant of the countdown timer. It counts up to a designated number of milliseconds and then calls the onFinish() method.
    // The time is displayed in minutes and seconds.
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
        double doubleSecond = seconds - (minutes  * 60);
        int second = (int) doubleSecond;
        minute = (int) minutes;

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
    }
}
