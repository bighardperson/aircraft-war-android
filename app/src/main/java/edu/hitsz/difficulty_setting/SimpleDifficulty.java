package edu.hitsz.difficulty_setting;

import edu.hitsz.application.Game;
import edu.hitsz.factory.BossEnemyFactory;

public class SimpleDifficulty extends AbstractDifficulty {
    @Override
    protected void setBaseParams(Game game) {
        game.setEnemyMaxNumber(4);
        game.setHeroCycleDuration(220);
        game.setEliteCycleDuration(1500);
        game.setMobCycleDuration(1500);
        game.setEnemyGenerateCycleDuration(1400);
        game.setBossScoreThreshold(5000);
        game.setEliteHp(50);
        game.setHeroHp(1000);
        game.setHeropower(35);
    }

    @Override
    protected void tweakBoss(Game game) {
        BossEnemyFactory.configure(1000, 0, false);
    }

    @Override
    public String getDifficultyName() {
        return "简单";
    }
}
