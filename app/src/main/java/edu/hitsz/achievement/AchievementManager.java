package edu.hitsz.achievement;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 成就管理器：跟踪游戏内成就解锁条件，记录新解锁成就。
 */
public class AchievementManager {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Achievement IDs
    public static final int FIRST_KILL = 1;
    public static final int COMBO_5 = 2;
    public static final int COMBO_10 = 3;
    public static final int COMBO_20 = 4;
    public static final int BOSS_SLAYER = 5;
    public static final int HIGH_SCORE = 6;
    public static final int STAGE_5 = 7;

    private final List<Achievement> unlockedThisSession = new ArrayList<>();
    private int totalKills = 0;
    private int maxCombo = 0;
    private int bossesKilled = 0;
    private int highScore = 0;
    private int stageReached = 0;

    public List<Achievement> checkAchievements(long currentTimeMs) {
        List<Achievement> newlyUnlocked = new ArrayList<>();
        String now = LocalDateTime.now().format(TIME_FORMATTER);

        if (totalKills >= 1 && !isUnlocked(FIRST_KILL)) {
            Achievement a = new Achievement("首次击杀", "击败第一个敌人");
            a.setId(FIRST_KILL);
            a.setUnlocked(true);
            a.setUnlockTime(now);
            newlyUnlocked.add(a);
            markUnlocked(a);
        }
        if (maxCombo >= 5 && !isUnlocked(COMBO_5)) {
            Achievement a = new Achievement("连击达人", "达到 5 连击");
            a.setId(COMBO_5);
            a.setUnlocked(true);
            a.setUnlockTime(now);
            newlyUnlocked.add(a);
            markUnlocked(a);
        }
        if (maxCombo >= 10 && !isUnlocked(COMBO_10)) {
            Achievement a = new Achievement("连击大师", "达到 10 连击");
            a.setId(COMBO_10);
            a.setUnlocked(true);
            a.setUnlockTime(now);
            newlyUnlocked.add(a);
            markUnlocked(a);
        }
        if (maxCombo >= 20 && !isUnlocked(COMBO_20)) {
            Achievement a = new Achievement("连击之神", "达到 20 连击");
            a.setId(COMBO_20);
            a.setUnlocked(true);
            a.setUnlockTime(now);
            newlyUnlocked.add(a);
            markUnlocked(a);
        }
        if (bossesKilled >= 1 && !isUnlocked(BOSS_SLAYER)) {
            Achievement a = new Achievement("Boss 终结者", "击败 Boss");
            a.setId(BOSS_SLAYER);
            a.setUnlocked(true);
            a.setUnlockTime(now);
            newlyUnlocked.add(a);
            markUnlocked(a);
        }
        if (highScore >= 5000 && !isUnlocked(HIGH_SCORE)) {
            Achievement a = new Achievement("得分高手", "单局得分达到 5000");
            a.setId(HIGH_SCORE);
            a.setUnlocked(true);
            a.setUnlockTime(now);
            newlyUnlocked.add(a);
            markUnlocked(a);
        }
        if (stageReached >= 5 && !isUnlocked(STAGE_5)) {
            Achievement a = new Achievement("久经沙场", "到达第 5 关");
            a.setId(STAGE_5);
            a.setUnlocked(true);
            a.setUnlockTime(now);
            newlyUnlocked.add(a);
            markUnlocked(a);
        }
        return newlyUnlocked;
    }

    public void onEnemyKilled() {
        totalKills++;
    }

    public void onBossKilled() {
        bossesKilled++;
    }

    public void onCombo(int combo) {
        maxCombo = Math.max(maxCombo, combo);
    }

    public void onScore(int score) {
        highScore = Math.max(highScore, score);
    }

    public void onStageReached(int stage) {
        stageReached = Math.max(stageReached, stage);
    }

    public List<Achievement> getUnlockedThisSession() {
        return unlockedThisSession;
    }

    public void reset() {
        totalKills = 0;
        maxCombo = 0;
        bossesKilled = 0;
        highScore = 0;
        stageReached = 0;
        unlockedThisSession.clear();
    }

    private boolean isUnlocked(int id) {
        for (Achievement a : unlockedThisSession) {
            if (a.getId() == id) return true;
        }
        return false;
    }

    private void markUnlocked(Achievement achievement) {
        unlockedThisSession.add(achievement);
    }
}
