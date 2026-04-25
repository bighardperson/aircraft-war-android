package edu.hitsz.aircraft;

import edu.hitsz.BulletStrategy.Directshoot;
import edu.hitsz.application.Main;

import java.util.Random;

/**
 * 狙击敌人：停留在屏幕上方一段时间后向英雄位置发射子弹。
 */
public class SniperEnemy extends AbstractEnemy {
    private static final double MOVE_CHANGE_PROBABILITY = 0.05;
    private static final int MAX_HORIZONTAL_SPEED = 2;

    private final Random random = new Random();
    private int shootNum = 1;
    private int power = 35;
    private int direction = 1;
    private int hoverTime = 0;
    private static final int HOVER_DURATION = 1200;

    public SniperEnemy(int locationX, int locationY, int speedX, int speedY, int hp, int score) {
        super(locationX, locationY, speedX, speedY, hp, score, new Directshoot());
    }

    @Override
    public void forward() {
        hoverTime += 40;
        if (hoverTime >= HOVER_DURATION) {
            hoverTime = 0;
        }
        if (random.nextDouble() < MOVE_CHANGE_PROBABILITY) {
            speedX = random.nextInt(2 * MAX_HORIZONTAL_SPEED + 1) - MAX_HORIZONTAL_SPEED;
        }
        int newX = locationX + speedX;
        int newY = locationY + speedY / 3;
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
