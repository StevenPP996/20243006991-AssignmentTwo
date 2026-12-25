package com.example.whackamole;

public final class Player {
    private final String playerName;
    private final Avatar playerAvatar;
    private final int playerScore;

    Player(String name, Avatar avatar, int score) {
        playerName = name;
        playerAvatar = avatar;
        playerScore = score;
    }

    public String getPlayerName() {
        return playerName;
    }

    Avatar getPlayerAvatar() {
        return playerAvatar;
    }

    public int getPlayerScore() {
        return playerScore;
    }
}
