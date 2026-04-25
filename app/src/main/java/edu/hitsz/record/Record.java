package edu.hitsz.record;

public class Record {
    private long id;
    private int place;
    private String playerName;
    private int score;
    private String time;
    private String gameMode;

    public Record() {
        this(0L, 0, "", 0, "", "");
    }

    public Record(String playerName, int score, String time, String gameMode) {
        this(0L, 0, playerName, score, time, gameMode);
    }

    public Record(long id, int place, String playerName, int score, String time, String gameMode) {
        this.id = id;
        this.place = place;
        this.playerName = playerName;
        this.score = score;
        this.time = time;
        this.gameMode = gameMode;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getPlace() {
        return place;
    }

    public void setPlace(int place) {
        this.place = place;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getGameMode() {
        return gameMode;
    }

    public void setGameMode(String gameMode) {
        this.gameMode = gameMode;
    }
}
