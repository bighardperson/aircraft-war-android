package edu.hitsz.factory;

import edu.hitsz.aircraft.AbstractEnemy;
import edu.hitsz.aircraft.SniperEnemy;

public class SniperFactory implements EnemyFactory {
    private static int hp = 60;
    private static int score = 80;

    public static void setHp(int newHp) {
        hp = newHp;
    }

    public static void setScore(int newScore) {
        score = newScore;
    }

    @Override
    public AbstractEnemy createEnemy(int locationX, int locationY, int speedX, int speedY) {
        return new SniperEnemy(locationX, locationY, speedX, speedY, hp, score);
    }
}
