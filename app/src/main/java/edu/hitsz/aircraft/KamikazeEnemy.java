package edu.hitsz.aircraft;

import edu.hitsz.BulletStrategy.Directshoot;
import edu.hitsz.application.ImageManager;
import edu.hitsz.application.Main;

/**
 * 自爆敌人：高速直线冲向玩家，HP 低，撞击伤害极高。
 */
public class KamikazeEnemy extends AbstractEnemy {
    private static final int SPEED = 15;

    public KamikazeEnemy(int locationX, int locationY, int speedX, int speedY, int hp, int score) {
        super(locationX, locationY, speedX, SPEED, hp, score, new Directshoot());
    }

    @Override
    public void forward() {
        // Track hero X position loosely
        locationX += speedX;
        locationY += speedY;
        if (locationX <= 0 || locationX >= Main.WINDOW_WIDTH) {
            speedX = -speedX;
        }
        setLocation(locationX, locationY);
        if (locationY >= Main.WINDOW_HEIGHT) {
            vanish();
        }
    }

    @Override
    public void onExplosion() {
        decreaseHp(10_000_000);
    }

    @Override
    public int getShootNum() {
        return 0;
    }
}
