package edu.hitsz.factory;

import edu.hitsz.aircraft.AbstractEnemy;
import edu.hitsz.aircraft.SuperElite;

public class SuperEliteFactory implements EnemyFactory {
    private int hp = 120;
    private int score = 60;

    @Override
    public AbstractEnemy createEnemy(int locationX, int locationY, int speedX, int speedY) {
        return new SuperElite(locationX, locationY, speedX, speedY, hp, score);
    }

    public void setHp(int hp) {
        this.hp = hp;
    }
}
