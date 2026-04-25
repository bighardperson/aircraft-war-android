package edu.hitsz.factory;

import edu.hitsz.aircraft.AbstractEnemy;
import edu.hitsz.aircraft.EliteEnemy;

public class EliteEnemyFactory implements EnemyFactory {
    private static int hp = 50;
    private static int score = 30;

    @Override
    public AbstractEnemy createEnemy(int locationX, int locationY, int speedX, int speedY) {
        return new EliteEnemy(locationX, locationY, speedX, speedY, hp, score);
    }

    public static void setHp(int eliteHp) {
        hp = eliteHp;
    }
}
