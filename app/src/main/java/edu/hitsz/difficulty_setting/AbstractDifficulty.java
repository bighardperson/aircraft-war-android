package edu.hitsz.difficulty_setting;

import edu.hitsz.application.Game;

public abstract class AbstractDifficulty {
    public final void apply(Game game) {
        setBaseParams(game);
        tweakSpawn(game);
        tweakBoss(game);
    }

    protected abstract void setBaseParams(Game game);

    protected void tweakSpawn(Game game) {
    }

    protected void tweakBoss(Game game) {
    }

    public abstract String getDifficultyName();
}
