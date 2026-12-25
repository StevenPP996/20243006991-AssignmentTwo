package com.example.whackamole;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

public final class PlayerActivity extends Activity {
    static final String EXTRA_SCORE = "com.example.whackamole.FINAL_SCORE";

    private EditText playerName;
    private RadioGroup avatarOptions;
    private int finalScore;
    private Leaderboard leaderboard;
    private boolean submitted;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        finalScore = getIntent().getIntExtra(EXTRA_SCORE, 0);
        leaderboard = Leaderboard.getInstance(this);
        playerName = findViewById(R.id.et_playername);
        avatarOptions = findViewById(R.id.rg_avatar);

        TextView score = findViewById(R.id.tv_playerscore);
        score.setText(getString(R.string.score_value, finalScore));
        findViewById(R.id.btn_submit).setOnClickListener(this::onClickSubmit);
    }

    public void onClickSubmit(View view) {
        if (submitted) {
            return;
        }

        String name = playerName.getText().toString().trim();
        if (name.isEmpty()) {
            playerName.requestFocus();
            playerName.setError(getString(R.string.name_required));
            return;
        }

        Avatar avatar = selectedAvatar();
        if (avatar == null) {
            Toast.makeText(this, R.string.avatar_required, Toast.LENGTH_SHORT).show();
            return;
        }

        submitted = true;
        leaderboard.updateLeaderboard(new Player(name, avatar, finalScore));
        startActivity(new Intent(this, LeaderboardActivity.class));
        finish();
    }

    private Avatar selectedAvatar() {
        int selected = avatarOptions.getCheckedRadioButtonId();
        if (selected == R.id.rb_grey) return Avatar.GREY;
        if (selected == R.id.rb_blue) return Avatar.BLUE;
        if (selected == R.id.rb_orange) return Avatar.ORANGE;
        if (selected == R.id.rb_green) return Avatar.GREEN;
        if (selected == R.id.rb_purple) return Avatar.PURPLE;
        if (selected == R.id.rb_pink) return Avatar.PINK;
        return null;
    }
}
