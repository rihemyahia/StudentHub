package com.example.spoonful;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class FocusActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_TITLE = "focus_task_title";
    private static final long SESSION_LENGTH_MS = 25 * 60 * 1000L;
    private static final String STATE_REMAINING = "remaining_millis";
    private static final String STATE_WAS_RUNNING = "was_running";
    private static final String STATE_HAS_STARTED = "has_started";

    private TextView tvTimer;
    private TextView tvHint;
    private ProgressBar progress;
    private MaterialButton btnStartPause;
    private long remainingMillis = SESSION_LENGTH_MS;
    private boolean hasStarted;
    private boolean isRunning;
    private CountDownTimer countDownTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_focus);

        tvTimer = findViewById(R.id.tvFocusTimer);
        tvHint = findViewById(R.id.tvFocusHint);
        progress = findViewById(R.id.progressFocus);
        btnStartPause = findViewById(R.id.btnFocusStartPause);
        TextView tvTask = findViewById(R.id.tvFocusTask);

        String taskTitle = getIntent().getStringExtra(EXTRA_TASK_TITLE);
        tvTask.setText(taskTitle == null || taskTitle.trim().isEmpty()
                ? getString(R.string.focus_title)
                : taskTitle);

        if (savedInstanceState != null) {
            remainingMillis = savedInstanceState.getLong(STATE_REMAINING, SESSION_LENGTH_MS);
            hasStarted = savedInstanceState.getBoolean(STATE_HAS_STARTED, false);
        }

        renderTimer();
        updateControls();
        btnStartPause.setOnClickListener(v -> toggleTimer());
        findViewById(R.id.btnFocusReset).setOnClickListener(v -> resetTimer());

        if (savedInstanceState != null && savedInstanceState.getBoolean(STATE_WAS_RUNNING, false)) {
            startTimer();
        }
    }

    private void toggleTimer() {
        if (isRunning) {
            countDownTimer.cancel();
            countDownTimer = null;
            isRunning = false;
            tvHint.setText(R.string.focus_ready_hint);
            updateControls();
            return;
        }

        if (remainingMillis <= 0) {
            remainingMillis = SESSION_LENGTH_MS;
        }
        hasStarted = true;
        startTimer();
    }

    private void startTimer() {
        isRunning = true;
        tvHint.setText(R.string.focus_running_hint);
        updateControls();
        countDownTimer = new CountDownTimer(remainingMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                remainingMillis = millisUntilFinished;
                renderTimer();
            }

            @Override
            public void onFinish() {
                remainingMillis = 0;
                countDownTimer = null;
                isRunning = false;
                renderTimer();
                tvHint.setText(R.string.focus_complete);
                updateControls();
                Toast.makeText(FocusActivity.this, R.string.focus_complete, Toast.LENGTH_LONG).show();
            }
        }.start();
    }

    private void resetTimer() {
        if (isRunning) {
            countDownTimer.cancel();
            countDownTimer = null;
            isRunning = false;
        }
        remainingMillis = SESSION_LENGTH_MS;
        hasStarted = false;
        tvHint.setText(R.string.focus_ready_hint);
        renderTimer();
        updateControls();
    }

    private void renderTimer() {
        long seconds = Math.max(0, remainingMillis / 1000);
        tvTimer.setText(String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60));
        progress.setProgress((int) (remainingMillis / 1000));
    }

    private void updateControls() {
        if (isRunning) {
            btnStartPause.setText(R.string.focus_pause);
        } else if (hasStarted && remainingMillis > 0) {
            btnStartPause.setText(R.string.focus_resume);
        } else {
            btnStartPause.setText(R.string.focus_start);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putLong(STATE_REMAINING, remainingMillis);
        outState.putBoolean(STATE_WAS_RUNNING, isRunning);
        outState.putBoolean(STATE_HAS_STARTED, hasStarted);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
        isRunning = false;
        super.onDestroy();
    }
}
