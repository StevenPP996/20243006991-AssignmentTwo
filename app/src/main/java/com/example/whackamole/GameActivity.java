package com.example.whackamole;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import java.util.ArrayList;
import java.util.List;

public final class GameActivity extends Activity {
    private static final int[] HOLE_IDS = {
            R.id.iv_without_mole_01, R.id.iv_without_mole_02, R.id.iv_without_mole_03,
            R.id.iv_without_mole_04, R.id.iv_without_mole_05, R.id.iv_without_mole_06,
            R.id.iv_without_mole_07, R.id.iv_without_mole_08, R.id.iv_without_mole_09
    };

    private GameLogic gameLogic;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        List<ImageView> moleViews = new ArrayList<>(HOLE_IDS.length);
        for (int id : HOLE_IDS) {
            moleViews.add(findViewById(id));
        }
        gameLogic = new GameLogic(this, moleViews, findViewById(R.id.tv_score_text),
                findViewById(R.id.tv_timer_text), this::showPlayerScreen);
        if (savedInstanceState != null) {
            gameLogic.restoreState(savedInstanceState);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        gameLogic.startGame();
    }

    @Override
    protected void onPause() {
        gameLogic.pauseGame();
        super.onPause();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        gameLogic.saveState(outState);
    }

    private void showPlayerScreen(int finalScore) {
        Intent playerScreen = new Intent(this, PlayerActivity.class);
        playerScreen.putExtra(PlayerActivity.EXTRA_SCORE, finalScore);
        startActivity(playerScreen);
        finish();
    }
}
