package edu.hitsz.aircraft;

import edu.hitsz.BulletStrategy.Directshoot;
import edu.hitsz.application.Main;

import java.util.Random;

/**
 * 坦克敌人：超高 HP，极慢移动，击杀给高分。
 */
public class TankEnemy extends AbstractEnemy {
    private static final double MOVE_CHANGE_PROBABILITY = 0.02;

    private final Random random = new Random();
    private int shootNum = 2;
    private int power = 25;
    private int direction = 1;

    public TankEnemy(int locationX, int locationY, int speedX, int speedY, int hp, int score) {
        super(locationX, locationY, speedX, speedY, hp, score, new Directshoot());
    }

    @Override
    public void forward() {
        if (random.nextDouble() < MOVE_CHANGE_PROBABILITY) {
            speedX = random.nextInt(3) - 1;
        }
        int newX = locationX + speedX;
        int newY = locationY + speedY;
        if (newX <= 0 || newX >= Main.WINDOW_WIDTH) {
            speedX = -speedX;
            newX = Math.max(0, Math.min(newX, Main.WINDOW_WIDTH));
        }
        setLocation(newX, newY);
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
        return shootNum;
    }

    @Override
    public int getPower() {
        return power;
    }

    @Override
    public int getDirection() {
        return direction;
    }
}
