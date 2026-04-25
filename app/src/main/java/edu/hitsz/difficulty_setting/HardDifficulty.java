package edu.hitsz.difficulty_setting;

import edu.hitsz.application.Game;
import edu.hitsz.factory.BossEnemyFactory;

public class HardDifficulty extends AbstractDifficulty {
    @Override
    protected void setBaseParams(Game game) {
        game.setEnemyMaxNumber(8);
        game.setHeroCycleDuration(240);
        game.setEliteCycleDuration(1100);
        game.setMobCycleDuration(1200);
        game.setEnemyGenerateCycleDuration(1100);
        game.setBossScoreThreshold(2000);
        game.setEliteHp(90);
        game.setHeroHp(700);
        game.setHeropower(25);
        game.enableDynamicDifficulty(true);
        game.setDifficultyIncreaseInterval(10000);
    }

    @Override
    protected void tweakBoss(Game game) {
        BossEnemyFactory.configure(2000, 300, true);
    }

    @Override
    public String getDifficultyName() {
        return "困难";
    }
}
