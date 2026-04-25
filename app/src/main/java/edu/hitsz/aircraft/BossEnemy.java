package edu.hitsz.aircraft;

import edu.hitsz.BulletStrategy.Directshoot;
import edu.hitsz.BulletStrategy.Roundshoot;
import edu.hitsz.application.Main;

public class BossEnemy extends AbstractEnemy {
    private static final int MOVE_AMPLITUDE = 100;
    private static final int MOVE_PERIOD = 100;

    public enum Phase {
        PHASE_1(1.0f),
        PHASE_2(0.7f),
        PHASE_3(0.4f);

        public final float hpThreshold;

        Phase(float hpThreshold) {
            this.hpThreshold = hpThreshold;
        }
    }

    private final int initialX;
    private int shootNum = 20;
    private int power = 40;
    private int direction = 1;
    private int moveTimer = 0;

    private Phase currentPhase = Phase.PHASE_1;
    private int attackCycleTime = 0;
    private boolean warningActive = false;
    private int warningTimer = 0;
    private static final int WARNING_DURATION = 1000;
    private int warningX = 0;
    private int lastWarningTime = 0;

    public BossEnemy(int locationX, int locationY, int speedX, int speedY, int hp, int score) {
        super(locationX, locationY, speedX, speedY, hp, score, new Directshoot());
        this.initialX = locationX;
    }

    public void checkPhase() {
        float hpRatio = (float) getHp() / maxHp;
        if (hpRatio <= Phase.PHASE_3.hpThreshold && currentPhase != Phase.PHASE_3) {
            currentPhase = Phase.PHASE_3;
            shootNum = 30;
            power = 50;
            setBulletStrategy(new Roundshoot());
        } else if (hpRatio <= Phase.PHASE_2.hpThreshold && currentPhase != Phase.PHASE_2 && currentPhase != Phase.PHASE_3) {
            currentPhase = Phase.PHASE_2;
            shootNum = 25;
            power = 45;
            setBulletStrategy(new Roundshoot());
        }
    }

    public Phase getCurrentPhase() {
        return currentPhase;
    }

    public boolean isWarningActive() {
        return warningActive;
    }

    public int getWarningX() {
        return warningX;
    }

    public int getMaxHp() {
        return maxHp;
    }

    @Override
    public void forward() {
        moveTimer++;
        int period = currentPhase == Phase.PHASE_3 ? MOVE_PERIOD / 2 : MOVE_PERIOD;
        if (moveTimer >= period) {
            moveTimer = 0;
        }
        double angle = 2 * Math.PI * moveTimer / period;
        int amplitude = currentPhase == Phase.PHASE_3 ? MOVE_AMPLITUDE * 2 : MOVE_AMPLITUDE;
        int newX = initialX + (int) (amplitude * Math.sin(angle));
        newX = Math.max(0, Math.min(newX, Main.WINDOW_WIDTH));
        int newY = Math.max(0, locationY + speedY / 3);
        setLocation(newX, newY);
        if (locationY >= Main.WINDOW_HEIGHT) {
            vanish();
        }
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

    public void updateWarning(int timeInterval) {
        if (warningActive) {
            warningTimer += timeInterval;
            if (warningTimer >= WARNING_DURATION) {
                warningActive = false;
                warningTimer = 0;
            }
        }
    }

    public void triggerWarning(int time) {
        warningActive = true;
        warningTimer = 0;
        warningX = initialX + (int) ((Math.random() - 0.5) * 200);
        lastWarningTime = time;
    }

    @Override
    public void decreaseHp(int decrease) {
        super.decreaseHp(decrease);
        checkPhase();
    }
}
