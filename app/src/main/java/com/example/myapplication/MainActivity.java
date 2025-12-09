package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView timerTextView;
    private Button btnStart, btnPause, btnReset, btnStudyProgress;
    private Button btn10min, btn20min, btn30min, btn40min;
    private Switch toggleTheme;

    private Handler handler = new Handler(Looper.getMainLooper());
    private long startTime = 0L;
    private long timeInMilliseconds = 0L;
    private long timeSwapBuff = 0L;
    private long updatedTime = 0L;
    private boolean isRunning = false;
    
    // For Countdown
    private CountDownTimer countDownTimer;
    private boolean isCountdown = false;
    private long timeLeftInMillis = 0L;

    private Runnable updateTimerThread = new Runnable() {
        public void run() {
            timeInMilliseconds = SystemClock.uptimeMillis() - startTime;
            updatedTime = timeSwapBuff + timeInMilliseconds;

            int secs = (int) (updatedTime / 1000);
            int mins = secs / 60;
            secs = secs % 60;
            int hours = mins / 60;
            mins = mins % 60;

            timerTextView.setText(String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, mins, secs));
            handler.postDelayed(this, 0);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        timerTextView = findViewById(R.id.timerTextView);
        btnStart = findViewById(R.id.btnStart);
        btnPause = findViewById(R.id.btnPause);
        btnReset = findViewById(R.id.btnReset);
        btnStudyProgress = findViewById(R.id.btnStudyProgress);
        
        btn10min = findViewById(R.id.btn10min);
        btn20min = findViewById(R.id.btn20min);
        btn30min = findViewById(R.id.btn30min);
        btn40min = findViewById(R.id.btn40min);
        toggleTheme = findViewById(R.id.switchTheme);

        // Check current night mode and set toggle state
        int currentNightMode = getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        if (currentNightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES) {
             toggleTheme.setChecked(true);
             toggleTheme.setText("Dark Mode");
        } else {
             toggleTheme.setChecked(false);
             toggleTheme.setText("Light Mode");
        }


        toggleTheme.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                    toggleTheme.setText("Dark Mode");
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                    toggleTheme.setText("Light Mode");
                }
            }
        });

        View.OnClickListener presetListener = view -> {
            stopTimer();
            isCountdown = true;
            long minutes = 0;
            if (view.getId() == R.id.btn10min) minutes = 10;
            else if (view.getId() == R.id.btn20min) minutes = 20;
            else if (view.getId() == R.id.btn30min) minutes = 30;
            else if (view.getId() == R.id.btn40min) minutes = 40;
            
            timeLeftInMillis = minutes * 60 * 1000;
            updateCountDownText();
        };

        btn10min.setOnClickListener(presetListener);
        btn20min.setOnClickListener(presetListener);
        btn30min.setOnClickListener(presetListener);
        btn40min.setOnClickListener(presetListener);

        btnStart.setOnClickListener(view -> {
            if (isCountdown) {
                if (!isRunning) {
                    startCountDown();
                }
            } else {
                if (!isRunning) {
                    startTime = SystemClock.uptimeMillis();
                    handler.postDelayed(updateTimerThread, 0);
                    isRunning = true;
                    updateButtons();
                }
            }
        });

        btnPause.setOnClickListener(view -> {
            if (isCountdown) {
                if (isRunning) {
                    pauseCountDown();
                }
            } else {
                if (isRunning) {
                    timeSwapBuff += timeInMilliseconds;
                    handler.removeCallbacks(updateTimerThread);
                    isRunning = false;
                    updateButtons();
                }
            }
        });

        btnReset.setOnClickListener(view -> {
            stopTimer();
            isCountdown = false;
            timerTextView.setText(getString(R.string.timer_default));
        });

        btnStudyProgress.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, StudyProgressActivity.class);
            startActivity(intent);
        });

        updateButtons();
    }
    
    private void startCountDown() {
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateCountDownText();
            }

            @Override
            public void onFinish() {
                isRunning = false;
                updateButtons();
            }
        }.start();
        isRunning = true;
        updateButtons();
    }
    
    private void pauseCountDown() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isRunning = false;
        updateButtons();
    }
    
    private void stopTimer() {
        if (isCountdown) {
             if (countDownTimer != null) {
                countDownTimer.cancel();
            }
            isRunning = false;

        } else {
            if (isRunning) {
                handler.removeCallbacks(updateTimerThread);
                isRunning = false;
            }
            timeSwapBuff = 0L;
        }
        updateButtons();
    }

    private void updateCountDownText() {
        int minutes = (int) (timeLeftInMillis / 1000) / 60;
        int seconds = (int) (timeLeftInMillis / 1000) % 60;
        int hours = minutes / 60;
        minutes = minutes % 60;

        timerTextView.setText(String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds));
    }

    private void updateButtons() {
        btnStart.setEnabled(!isRunning);
        btnPause.setEnabled(isRunning);
        btnReset.setEnabled(true);
    }
}