package edu.hitsz.combo;

/**
 * 连击系统：追踪连续击杀，根据连击数计算得分倍率。
 * 中断条件：超过超时时间未击杀 或 英雄被击中。
 */
public class ComboManager {
    private static final long COMBO_TIMEOUT_MS = 3000;
    private static final int[] THRESHOLDS = {0, 5, 10, 20};
    private static final double[] MULTIPLIERS = {1.0, 1.5, 2.0, 3.0};

    private int comboCount = 0;
    private long lastKillTime = 0;

    public void onEnemyKilled(long currentTimeMs) {
        if (currentTimeMs - lastKillTime > COMBO_TIMEOUT_MS) {
            comboCount = 0;
        }
        comboCount++;
        lastKillTime = currentTimeMs;
    }

    public void onHit() {
        comboCount = 0;
        lastKillTime = 0;
    }

    public double getMultiplier() {
        if (comboCount < THRESHOLDS[1]) return MULTIPLIERS[0];
        if (comboCount < THRESHOLDS[2]) return MULTIPLIERS[1];
        if (comboCount < THRESHOLDS[3]) return MULTIPLIERS[2];
        return MULTIPLIERS[3];
    }

    public int getComboCount() {
        return comboCount;
    }

    public int getMultiplierTier() {
        if (comboCount < THRESHOLDS[1]) return 0;
        if (comboCount < THRESHOLDS[2]) return 1;
        if (comboCount < THRESHOLDS[3]) return 2;
        return 3;
    }

    public void tick(long currentTimeMs) {
        if (lastKillTime > 0 && currentTimeMs - lastKillTime > COMBO_TIMEOUT_MS) {
            comboCount = 0;
            lastKillTime = 0;
        }
    }

    public void reset() {
        comboCount = 0;
        lastKillTime = 0;
    }
}
