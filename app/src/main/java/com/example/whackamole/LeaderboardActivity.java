package com.example.whackamole;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

public final class LeaderboardActivity extends Activity {
    private static final int[] ROW_IDS = {
            R.id.leaderboard_row_1, R.id.leaderboard_row_2, R.id.leaderboard_row_3,
            R.id.leaderboard_row_4, R.id.leaderboard_row_5
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        List<Player> players = Leaderboard.getInstance(this).getLeaderboard();
        findViewById(R.id.tv_empty_leaderboard).setVisibility(
                players.isEmpty() ? View.VISIBLE : View.GONE);
        for (int index = 0; index < players.size(); index++) {
            bindPlayer(ROW_IDS[index], players.get(index));
        }
    }

    private void bindPlayer(int rowId, Player player) {
        View row = findViewById(rowId);
        ImageView avatar = row.findViewById(R.id.iv_leaderboard_avatar);
        TextView name = row.findViewById(R.id.tv_leaderboard_name);
        TextView score = row.findViewById(R.id.tv_leaderboard_score);

        avatar.setImageResource(player.getPlayerAvatar().getDrawableId());
        name.setText(getString(R.string.leaderboard_name, player.getPlayerName()));
        score.setText(getString(R.string.leaderboard_score, player.getPlayerScore()));
        row.setVisibility(View.VISIBLE);
    }
}
