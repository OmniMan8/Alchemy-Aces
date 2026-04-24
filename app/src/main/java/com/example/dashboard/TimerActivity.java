package com.example.dashboard;

import android.Manifest;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.IBinder;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.Locale;

public class TimerActivity extends AppCompatActivity {

    private EditText inputStudyMinutes;
    private EditText inputBreakMinutes;
    private TextView countdownText, intervalStatusText;
    private Button buttonStart;
    private Button buttonPauseResume;
    private Button buttonStop;
    private Button homeButton;
    private CountDownTimer countdownTimer;
    private boolean timerRunning;
    private boolean isStudyInterval = true;
    private long timeLeftInMillis;
    private long endTime;

    private NotificationHelperStudySession notificationHelper;
    private AudioService audioService;
    private boolean bound = false;
    private ToggleButton toggleButton;
    private static final String STUDY_AUDIO_URL = "https://codeskulptor-demos.commondatastorage.googleapis.com/GalaxyInvaders/theme_01.mp3";
    private static final String BREAK_AUDIO_URL = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3";
    private final ServiceConnection connection = new ServiceConnection()
    {
        @Override
        public void onServiceConnected(ComponentName className, IBinder service) {
            AudioService.LocalBinder binder = (AudioService.LocalBinder) service;
            audioService = binder.getService();
            bound = true;
            
            SharedPreferences prefs = getSharedPreferences("prefs", MODE_PRIVATE);
            boolean shouldBePlaying = prefs.getBoolean("isMusicChecked", false);
            toggleButton.setChecked(shouldBePlaying);

            if (shouldBePlaying && !audioService.isPlaying()) {
                audioService.playAudio(isStudyInterval ? STUDY_AUDIO_URL : BREAK_AUDIO_URL);
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName arg0) {
            bound = false;
            audioService = null;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timer);
        notificationHelper = new NotificationHelperStudySession(this);
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
            }
        }
        intervalStatusText = findViewById(R.id.interval_status_text);
        inputStudyMinutes = findViewById(R.id.input_study_minutes);
        inputBreakMinutes = findViewById(R.id.input_break_minutes);
        homeButton = findViewById(R.id.homeBtn);
        countdownText = findViewById(R.id.countdown_text);
        buttonStart = findViewById(R.id.button_start);
        buttonPauseResume = findViewById(R.id.button_pause_resume);
        buttonStop = findViewById(R.id.button_stop);

        toggleButton = findViewById(R.id.toggle_music_button);
        
        Intent intent = new Intent(this, AudioService.class);
        startService(intent);
        bindService(intent, connection, Context.BIND_AUTO_CREATE);

        isStudyInterval = true;
        intervalStatusText.setText("Study Interval");

        buttonStart.setOnClickListener(v -> {
            if (timeLeftInMillis == 0) {
                String input = isStudyInterval ?
                        inputStudyMinutes.getText().toString() :
                        inputBreakMinutes.getText().toString();

                if (input.isEmpty()) {
                    Toast.makeText(TimerActivity.this,
                            isStudyInterval ? "Please enter study minutes." : "Please enter break minutes.",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                timeLeftInMillis = Long.parseLong(input) * 60000;
            }
            startTimer();
        });

        buttonPauseResume.setOnClickListener(v -> {
            if (timerRunning) {
                pauseTimer();
            } else {
                resumeTimer();

            }
        });

        buttonStop.setOnClickListener(v -> stopTimer());

        homeButton.setOnClickListener(v -> {
            Intent homeIntent = new Intent(TimerActivity.this, MainActivity.class);
            startActivity(homeIntent);
        });

        toggleButton.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences prefs = getSharedPreferences("prefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("isMusicChecked", isChecked);
            editor.apply();

            if (bound && audioService != null) {
                if (isChecked) {
                    audioService.playAudio(isStudyInterval ? STUDY_AUDIO_URL : BREAK_AUDIO_URL);
                } else {
                    audioService.stopAudio();
                }
            }
        });

        updateButtons();

    }

    @Override
    protected void onStart() {
        super.onStart();
        if (!bound) {
            Intent intent = new Intent(this, AudioService.class);
            bindService(intent, connection, Context.BIND_AUTO_CREATE);
        }

        SharedPreferences prefs = getSharedPreferences("prefs", MODE_PRIVATE);
        boolean isChecked = prefs.getBoolean("isMusicChecked", false);
        toggleButton.setChecked(isChecked);
        inputStudyMinutes.setText(prefs.getString("studyMinutes", ""));
        inputBreakMinutes.setText(prefs.getString("breakMinutes", ""));
        isStudyInterval = prefs.getBoolean("isStudyInterval", true);
        intervalStatusText.setText(isStudyInterval ? "Study Interval" : "Break Interval");

        timeLeftInMillis = prefs.getLong("millisLeft", 0);
        timerRunning = prefs.getBoolean("timerRunning", false);

        if (timerRunning) {
            endTime = prefs.getLong("endTime", 0);
            timeLeftInMillis = endTime - System.currentTimeMillis();

            if (timeLeftInMillis < 0) {
                timeLeftInMillis = 0;
                timerRunning = false;
                isStudyInterval = true;
                intervalStatusText.setText("Study Interval");
            } else {
                startTimer();
            }
        }
        updateCountdownText();
        updateButtons();
    }

    private void startTimer() {
        endTime = System.currentTimeMillis() + timeLeftInMillis;
        countdownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateCountdownText();
            }

            @Override
            public void onFinish() {
                if (isStudyInterval) {
                    Toast.makeText(TimerActivity.this, "Study session ended. Starting break!", Toast.LENGTH_SHORT).show();
                    notificationHelper.showNotificationTimer("Break Interval", "Study session ended. Starting break!");
                    handleIntervalChange(false);
                    isStudyInterval = false;
                    intervalStatusText.setText("Break Interval");

                    String breakInput = inputBreakMinutes.getText().toString();
                    if (!breakInput.isEmpty()) {
                        timeLeftInMillis = Long.parseLong(breakInput) * 60000;
                        startTimer();
                    } else {
                        stopTimer();
                        Toast.makeText(TimerActivity.this, "Please enter break minutes to continue.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(TimerActivity.this, "Break ended. Back to study!", Toast.LENGTH_SHORT).show();
                    notificationHelper.showNotificationTimer("Study Interval", "Break ended. Back to study!");
                    handleIntervalChange(true);
                    isStudyInterval = true;
                    intervalStatusText.setText("Study Interval");

                    String studyInput = inputStudyMinutes.getText().toString();
                    if (!studyInput.isEmpty()) {
                        timeLeftInMillis = Long.parseLong(studyInput) * 60000;
                        startTimer();
                    } else {
                        stopTimer();
                        Toast.makeText(TimerActivity.this, "Please enter study minutes to continue.", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        }.start();

        timerRunning = true;
        updateButtons();
    }

    private void handleIntervalChange(boolean isStudy) {
        if (bound && audioService != null && toggleButton.isChecked()) {
            audioService.stopAudio();
            audioService.playAudio(isStudy ? STUDY_AUDIO_URL : BREAK_AUDIO_URL);
        }
    }

    private void pauseTimer() {
        if (countdownTimer != null) {
            countdownTimer.cancel();
        }
        timerRunning = false;
        updateButtons();
        if (bound && audioService != null) {
            audioService.pauseAudio();
        }
    }

    private void resumeTimer() {
        startTimer();
        if (toggleButton.isChecked() && bound && audioService != null) {
            // Only play audio if it's not already playing
            if (!audioService.isPlaying()) {
                audioService.playAudio(isStudyInterval ? STUDY_AUDIO_URL : BREAK_AUDIO_URL);
            }
        }
    }

    private void stopTimer() {
        if (countdownTimer != null) {
            countdownTimer.cancel();
        }
        timeLeftInMillis = 0;
        timerRunning = false;
        isStudyInterval = true;
        intervalStatusText.setText("Study Interval");
        updateCountdownText();
        updateButtons();

        if (bound && audioService != null) {
            audioService.stopAudio();
        }
        toggleButton.setChecked(false);
    }

    private void updateCountdownText() {
        int minutes = (int) (timeLeftInMillis / 1000) / 60;
        int seconds = (int) (timeLeftInMillis / 1000) % 60;
        String timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        countdownText.setText(timeFormatted);
    }

    private void updateButtons() {
        buttonStart.setVisibility(timerRunning || timeLeftInMillis > 0 ? View.INVISIBLE : View.VISIBLE);
        buttonPauseResume.setVisibility(timerRunning || timeLeftInMillis > 0 ? View.VISIBLE : View.INVISIBLE);
        buttonPauseResume.setText(timerRunning ? "Pause" : "Resume");
        buttonStop.setVisibility(timerRunning || timeLeftInMillis > 0 ? View.VISIBLE : View.INVISIBLE);
    }

    @Override
    protected void onStop() {
        super.onStop();
        SharedPreferences prefs = getSharedPreferences("prefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putBoolean("isMusicChecked", toggleButton.isChecked());
        editor.putLong("millisLeft", timeLeftInMillis);
        editor.putBoolean("timerRunning", timerRunning);
        editor.putLong("endTime", endTime);
        editor.putBoolean("isStudyInterval", isStudyInterval);
        editor.putString("studyMinutes", inputStudyMinutes.getText().toString());
        editor.putString("breakMinutes", inputBreakMinutes.getText().toString());
        editor.apply();

        if (countdownTimer != null) {
            countdownTimer.cancel();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (bound) {
            unbindService(connection);
            bound = false;
        }

        if (!toggleButton.isChecked() && AudioService.getInstance() != null) {
            AudioService.getInstance().stopAudio();
            stopService(new Intent(this, AudioService.class));
        }
    }

}