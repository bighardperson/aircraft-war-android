package edu.hitsz.factory;

import edu.hitsz.aircraft.AbstractEnemy;
import edu.hitsz.aircraft.TankEnemy;

public class TankFactory implements EnemyFactory {
    private static int hp = 200;
    private static int score = 150;

    public static void setHp(int newHp) {
        hp = newHp;
    }

    public static void setScore(int newScore) {
        score = newScore;
    }

    @Override
    public AbstractEnemy createEnemy(int locationX, int locationY, int speedX, int speedY) {
        return new TankEnemy(locationX, locationY, speedX, speedY, hp, score);
    }
}
