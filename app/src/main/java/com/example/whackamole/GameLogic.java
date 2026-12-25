package com.example.whackamole;

import android.content.Context;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class GameLogic {
    private static final long GAME_DURATION = 30_000L;
    private static final long MOLE_DISPLAY_TIME = 1_000L;
    private static final long TIMER_TICK = 1_000L;
    private static final int NO_MOLE = -1;

    interface OnGameFinishedListener {
        void onGameFinished(int finalScore);
    }

    private final Context context;
    private final TextView scoreTextView;
    private final TextView timerTextView;
    private final OnGameFinishedListener finishedListener;
    private final ArrayList<Mole> moles = new ArrayList<>();
    private final Random random = new Random();
    private final Handler moleHandler = new Handler(Looper.getMainLooper());
    private final Runnable moleRunnable = this::advanceMoleLoop;

    private CountDownTimer gameTimer;
    private int currentScore;
    private int currentMoleIndex = NO_MOLE;
    private long gameEndsAt;
    private long nextMoleAt;
    private boolean isGameRunning;

    GameLogic(Context context, List<ImageView> moleViews, TextView scoreText,
            TextView timerText, OnGameFinishedListener finishedListener) {
        this.context = context;
        scoreTextView = scoreText;
        timerTextView = timerText;
        this.finishedListener = finishedListener;

        for (int index = 0; index < moleViews.size(); index++) {
            Mole mole = new Mole(index, moleViews.get(index));
            moles.add(mole);
            mole.getImageView().setOnClickListener(view -> onMoleTapped(mole));
        }
    }

    public void startGame() {
        if (isGameRunning) {
            return;
        }

        long now = SystemClock.elapsedRealtime();
        if (gameEndsAt == 0) {
            gameEndsAt = now + GAME_DURATION;
            nextMoleAt = now;
        }
        isGameRunning = true;
        updateScoreText();
        startTimer();
        if (isGameRunning) {
            startMoleLoop();
        }
    }

    public void startTimer() {
        long remaining = gameEndsAt - SystemClock.elapsedRealtime();
        if (remaining <= 0) {
            finishGame();
            return;
        }

        updateTimerText(remaining);
        gameTimer = new CountDownTimer(remaining, TIMER_TICK) {
            @Override
            public void onTick(long millisUntilFinished) {
                updateTimerText(gameEndsAt - SystemClock.elapsedRealtime());
            }

            @Override
            public void onFinish() {
                finishGame();
            }
        }.start();
    }

    void pauseGame() {
        // The round deadline keeps running while the activity is off screen.
        isGameRunning = false;
        stopMoleLoop();
        if (gameTimer != null) {
            gameTimer.cancel();
            gameTimer = null;
        }
    }

    void saveState(Bundle state) {
        state.putLong("gameEndsAt", gameEndsAt);
        state.putLong("nextMoleAt", nextMoleAt);
        state.putInt("currentScore", currentScore);
        state.putInt("currentMoleIndex", currentMoleIndex);
        state.putBoolean("moleVisible",
                currentMoleIndex != NO_MOLE && moles.get(currentMoleIndex).isVisible());
    }

    void restoreState(Bundle state) {
        gameEndsAt = state.getLong("gameEndsAt");
        nextMoleAt = state.getLong("nextMoleAt");
        currentScore = state.getInt("currentScore");
        currentMoleIndex = state.getInt("currentMoleIndex", NO_MOLE);
        if (currentMoleIndex != NO_MOLE && state.getBoolean("moleVisible")) {
            showMole(currentMoleIndex);
        }
    }

    private void startMoleLoop() {
        advanceMoleLoop();
    }

    private void advanceMoleLoop() {
        long now = SystemClock.elapsedRealtime();
        if (!isGameRunning || now >= gameEndsAt) {
            return;
        }

        if (now >= nextMoleAt) {
            hideMole();
            showMole(chooseNextMole());
            nextMoleAt = now + MOLE_DISPLAY_TIME;
        }
        moleHandler.postDelayed(moleRunnable, nextMoleAt - now);
    }

    private int chooseNextMole() {
        if (currentMoleIndex == NO_MOLE) {
            return random.nextInt(moles.size());
        }

        // Map a uniform draw onto the eight holes other than the previous one.
        int index = random.nextInt(moles.size() - 1);
        return index < currentMoleIndex ? index : index + 1;
    }

    private void stopMoleLoop() {
        moleHandler.removeCallbacks(moleRunnable);
    }

    private void showMole(int index) {
        currentMoleIndex = index;
        moles.get(index).setVisible(true);
    }

    private void hideMole() {
        if (currentMoleIndex != NO_MOLE) {
            moles.get(currentMoleIndex).setVisible(false);
        }
    }

    private void onMoleTapped(Mole mole) {
        long now = SystemClock.elapsedRealtime();
        if (isGameRunning && now < gameEndsAt && now < nextMoleAt
                && mole.getIndex() == currentMoleIndex && mole.isVisible()) {
            hideMole();
            currentScore++;
            updateScoreText();
        }
    }

    private void finishGame() {
        pauseGame();
        hideMole();
        updateTimerText(0);
        finishedListener.onGameFinished(currentScore);
    }

    private void updateScoreText() {
        scoreTextView.setText(context.getString(R.string.score_value, currentScore));
    }

    private void updateTimerText(long millisRemaining) {
        long seconds = (Math.max(0, millisRemaining) + TIMER_TICK - 1) / TIMER_TICK;
        timerTextView.setText(context.getString(R.string.timer_value, seconds));
    }
}
