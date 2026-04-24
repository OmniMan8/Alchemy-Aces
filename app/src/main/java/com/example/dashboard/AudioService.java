// AudioService.java
package com.example.dashboard;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Binder;
import android.os.IBinder;

import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;

public class AudioService extends Service {
    private final IBinder binder = new LocalBinder();
    private ExoPlayer exoPlayer;
    private String currentUrl;
    private static AudioService instance;

    public class LocalBinder extends Binder {
        AudioService getService() {
            return AudioService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        exoPlayer = new ExoPlayer.Builder(this).build();
    }

    public static AudioService getInstance() {
        return instance;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    public void playAudio(String url) {
        if (exoPlayer == null) {
            exoPlayer = new ExoPlayer.Builder(this).build();
        }

        currentUrl = url;
        MediaItem mediaItem = MediaItem.fromUri(url);
        exoPlayer.setMediaItem(mediaItem);
        exoPlayer.prepare();
        exoPlayer.play();

        // Save playing state
        SharedPreferences prefs = getSharedPreferences("audio_prefs", Context.MODE_PRIVATE);
        prefs.edit().putBoolean("isPlaying", true).apply();
    }

    public void stopAudio() {
        if (exoPlayer != null) {
            exoPlayer.stop();
            currentUrl = null;

            // Save stopped state
            SharedPreferences prefs = getSharedPreferences("audio_prefs", Context.MODE_PRIVATE);
            prefs.edit().putBoolean("isPlaying", false).apply();
        }
    }

    public void pauseAudio() {
        if (exoPlayer != null && exoPlayer.isPlaying()) {
            exoPlayer.pause();

            // Save paused state
            SharedPreferences prefs = getSharedPreferences("audio_prefs", Context.MODE_PRIVATE);
            prefs.edit().putBoolean("isPlaying", false).apply();
        }
    }

    public boolean isPlaying() {
        return exoPlayer != null && exoPlayer.isPlaying();
    }

    @Override
    public void onDestroy() {
        if (exoPlayer != null) {
            exoPlayer.release();
            exoPlayer = null;
        }
        instance = null;
        super.onDestroy();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_NOT_STICKY;
    }
}