package com.example.myapplication;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class StudyProgressActivity extends AppCompatActivity {
    
    private EditText etStudyHours;
    private Button btnStartStudy;
    private TextView tvStatus, tvTimer, tvSessionsLeft;

    private int totalSessions = 0;
    private int sessionsCompleted = 0;
    
    private CountDownTimer studyTimer;
    private CountDownTimer breakTimer;
    private boolean isStudyTime = false;
    private boolean isBreakTime = false;
    
    // Constants
    private static final long STUDY_DURATION_MS = 20 * 60 * 1000; // 20 minutes
    private static final long BREAK_DURATION_MS = 5 * 60 * 1000;  // 5 minutes

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_study_progress);

        etStudyHours = findViewById(R.id.etStudyHours);
        btnStartStudy = findViewById(R.id.btnStartStudy);
        tvStatus = findViewById(R.id.tvStatus);
        tvTimer = findViewById(R.id.tvTimer);
        tvSessionsLeft = findViewById(R.id.tvSessionsLeft);

        btnStartStudy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                initializeStudySession();
            }
        });
    }

    private void initializeStudySession() {
        String hoursStr = etStudyHours.getText().toString();
        if (hoursStr.isEmpty()) {
            tvStatus.setText("Enter valid hours");
            return;
        }

        try {
            double hours = Double.parseDouble(hoursStr);
            // Calculate total 20-min sessions
            // If hours = 1, sessions = 3 (60 / 20)
            totalSessions = (int) Math.ceil((hours * 60) / 20);
            sessionsCompleted = 0;
            
            updateSessionDisplay();
            startStudyTimer();
            
        } catch (NumberFormatException e) {
            tvStatus.setText("Invalid input");
        }
    }
    
    private void updateSessionDisplay() {
        int left = totalSessions - sessionsCompleted;
        if (left < 0) left = 0;
        tvSessionsLeft.setText("Sessions left: " + left);
    }

    private void startStudyTimer() {
        if (sessionsCompleted >= totalSessions) {
            tvStatus.setText("All study sessions completed!");
            tvTimer.setText("00:00");
            return;
        }

        isStudyTime = true;
        isBreakTime = false;
        tvStatus.setText("Studying...");
        
        if (studyTimer != null) studyTimer.cancel();
        
        studyTimer = new CountDownTimer(STUDY_DURATION_MS, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                updateTimerText(millisUntilFinished);
            }

            @Override
            public void onFinish() {
                sessionsCompleted++;
                updateSessionDisplay();
                startBreakTimer();
            }
        }.start();
    }

    private void startBreakTimer() {
        if (sessionsCompleted >= totalSessions) {
            tvStatus.setText("All sessions done! Great job!");
            tvTimer.setText("00:00");
            return;
        }

        isStudyTime = false;
        isBreakTime = true;
        tvStatus.setText("Break Time!");
        
        if (breakTimer != null) breakTimer.cancel();
        
        breakTimer = new CountDownTimer(BREAK_DURATION_MS, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                updateTimerText(millisUntilFinished);
            }

            @Override
            public void onFinish() {
                startStudyTimer();
            }
        }.start();
    }

    private void updateTimerText(long millisUntilFinished) {
        int minutes = (int) (millisUntilFinished / 1000) / 60;
        int seconds = (int) (millisUntilFinished / 1000) % 60;
        tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (studyTimer != null) studyTimer.cancel();
        if (breakTimer != null) breakTimer.cancel();
    }
}