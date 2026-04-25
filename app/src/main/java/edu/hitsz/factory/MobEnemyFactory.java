package edu.hitsz.factory;

import edu.hitsz.aircraft.AbstractEnemy;
import edu.hitsz.aircraft.MobEnemy;

public class MobEnemyFactory implements EnemyFactory {
    private int hp = 30;
    private int score = 10;

    @Override
    public AbstractEnemy createEnemy(int locationX, int locationY, int speedX, int speedY) {
        return new MobEnemy(locationX, locationY, speedX, speedY, hp, score);
    }

    public void setHp(int hp) {
        this.hp = hp;
    }
}
