package edu.hitsz.factory;

import edu.hitsz.aircraft.AbstractEnemy;
import edu.hitsz.aircraft.BossEnemy;

public class BossEnemyFactory implements EnemyFactory {
    private static int bossHpBase = 1000;
    private static int bossHpIncrement = 0;
    private static boolean enableIncrement = false;

    public static void configure(int base, int increment, boolean enable) {
        bossHpBase = base;
        bossHpIncrement = Math.max(0, increment);
        enableIncrement = enable;
    }

    @Override
    public AbstractEnemy createEnemy(int locationX, int locationY, int speedX, int speedY) {
        int hp = bossHpBase;
        if (enableIncrement) {
            bossHpBase += bossHpIncrement;
        }
        return new BossEnemy(locationX, locationY, speedX, speedY, hp, 1000);
    }
}
