package com.example.whackamole;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;

public final class Leaderboard {
    static final int MAX_LEADERBOARD_SIZE = 5;
    private static final String PREFERENCES_NAME = "leaderboard";
    private static final String SCORES_KEY = "scores";

    private static Leaderboard leaderboardInstance;

    private final ArrayList<Player> leaderboard = new ArrayList<>();
    private final SharedPreferences preferences;

    private Leaderboard(Context context) {
        preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
        loadScores();
    }

    public static synchronized Leaderboard getInstance(Context context) {
        if (leaderboardInstance == null) {
            leaderboardInstance = new Leaderboard(context.getApplicationContext());
        }
        return leaderboardInstance;
    }

    public synchronized void updateLeaderboard(Player newPlayer) {
        leaderboard.add(newPlayer);
        rankScores();
        saveScores();
    }

    public synchronized ArrayList<Player> getLeaderboard() {
        return new ArrayList<>(leaderboard);
    }

    private void rankScores() {
        // A stable sort keeps the earlier submission first when scores tie.
        Collections.sort(leaderboard, (first, second) ->
                Integer.compare(second.getPlayerScore(), first.getPlayerScore()));
        if (leaderboard.size() > MAX_LEADERBOARD_SIZE) {
            leaderboard.subList(MAX_LEADERBOARD_SIZE, leaderboard.size()).clear();
        }
    }

    private void loadScores() {
        try {
            JSONArray saved = new JSONArray(preferences.getString(SCORES_KEY, "[]"));
            for (int i = 0; i < saved.length(); i++) {
                JSONObject entry = saved.optJSONObject(i);
                if (entry == null) {
                    continue;
                }

                String name = entry.optString("name").trim();
                int score = entry.optInt("score", -1);
                if (!name.isEmpty() && score >= 0) {
                    Avatar avatar = Avatar.fromKey(entry.optString("avatar"));
                    leaderboard.add(new Player(name, avatar, score));
                }
            }
            rankScores();
        } catch (JSONException invalidScores) {
            // An unreadable preference should leave a usable, empty leaderboard.
            leaderboard.clear();
        }
    }

    private void saveScores() {
        JSONArray saved = new JSONArray();
        for (Player player : leaderboard) {
            JSONObject entry = new JSONObject();
            try {
                entry.put("name", player.getPlayerName());
                entry.put("avatar", player.getPlayerAvatar().name());
                entry.put("score", player.getPlayerScore());
            } catch (JSONException invalidEntry) {
                // All keys and values above are strings or integers accepted by JSONObject.
                throw new IllegalStateException("Could not encode leaderboard entry", invalidEntry);
            }
            saved.put(entry);
        }
        preferences.edit().putString(SCORES_KEY, saved.toString()).apply();
    }
}
