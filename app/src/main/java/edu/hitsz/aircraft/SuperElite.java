package edu.hitsz.aircraft;

import java.util.Random;

import edu.hitsz.BulletStrategy.Scattershoot;
import edu.hitsz.application.Game;
import edu.hitsz.application.Main;

public class SuperElite extends AbstractEnemy {
    private static final double MOVE_CHANGE_PROBABILITY = 0.1;
    private static final int MAX_HORIZONTAL_SPEED = 3;

    private final Random random = new Random();
    private int shootNum = 3;
    private int power = 30;
    private int direction = 1;

    public SuperElite(int locationX, int locationY, int speedX, int speedY, int hp, int score) {
        super(locationX, locationY, speedX, speedY, hp, score, new Scattershoot());
    }

    @Override
    public void forward() {
        if (random.nextDouble() < MOVE_CHANGE_PROBABILITY) {
            speedX = random.nextInt(2 * MAX_HORIZONTAL_SPEED + 1) - MAX_HORIZONTAL_SPEED;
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
    public int getScore() {
        return 60;
    }

    @Override
    public void onExplosion() {
        decreaseHp(80);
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
