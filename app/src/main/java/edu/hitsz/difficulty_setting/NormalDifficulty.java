package edu.hitsz.difficulty_setting;

import edu.hitsz.application.Game;
import edu.hitsz.factory.BossEnemyFactory;

public class NormalDifficulty extends AbstractDifficulty {
    @Override
    protected void setBaseParams(Game game) {
        game.setEnemyMaxNumber(6);
        game.setHeroCycleDuration(220);
        game.setEliteCycleDuration(1200);
        game.setMobCycleDuration(1200);
        game.setEnemyGenerateCycleDuration(1200);
        game.setBossScoreThreshold(3000);
        game.setEliteHp(70);
        game.setHeroHp(800);
        game.setHeropower(30);
        game.enableDynamicDifficulty(true);
        game.setDifficultyIncreaseInterval(10000);
    }

    @Override
    protected void tweakBoss(Game game) {
        BossEnemyFactory.configure(1500, 0, false);
    }

    @Override
    public String getDifficultyName() {
        return "普通";
    }
}
