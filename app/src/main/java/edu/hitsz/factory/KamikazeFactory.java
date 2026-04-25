package edu.hitsz.factory;

import edu.hitsz.aircraft.AbstractEnemy;
import edu.hitsz.aircraft.KamikazeEnemy;

public class KamikazeFactory implements EnemyFactory {
    private static int hp = 15;
    private static int score = 40;

    public static void setHp(int newHp) {
        hp = newHp;
    }

    public static void setScore(int newScore) {
        score = newScore;
    }

    @Override
    public AbstractEnemy createEnemy(int locationX, int locationY, int speedX, int speedY) {
        return new KamikazeEnemy(locationX, locationY, speedX, speedY, hp, score);
    }
}
