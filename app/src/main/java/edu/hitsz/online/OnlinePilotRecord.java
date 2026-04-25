package edu.hitsz.online;

public class OnlinePilotRecord {
    private final int rank;
    private final String pilotName;
    private final int score;
    private final String gameMode;
    private final String region;
    private final String source;

    public OnlinePilotRecord(int rank, String pilotName, int score, String gameMode, String region, String source) {
        this.rank = rank;
        this.pilotName = pilotName;
        this.score = score;
        this.gameMode = gameMode;
        this.region = region;
        this.source = source;
    }

    public int getRank() {
        return rank;
    }

    public String getPilotName() {
        return pilotName;
    }

    public int getScore() {
        return score;
    }

    public String getGameMode() {
        return gameMode;
    }

    public String getRegion() {
        return region;
    }

    public String getSource() {
        return source;
    }
}
