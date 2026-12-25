package com.example.whackamole;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

public final class MainActivity extends Activity {
    private boolean openingActivity;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        findViewById(R.id.btn_play).setOnClickListener(view -> onClickPlay());
        findViewById(R.id.btn_leaderboard).setOnClickListener(view -> onClickLeaderboard());
    }

    @Override
    protected void onResume() {
        super.onResume();
        openingActivity = false;
    }

    public void onClickPlay() {
        openActivity(GameActivity.class);
    }

    public void onClickLeaderboard() {
        openActivity(LeaderboardActivity.class);
    }

    private void openActivity(Class<? extends Activity> activity) {
        if (!openingActivity) {
            openingActivity = true;
            startActivity(new Intent(this, activity));
        }
    }
}
