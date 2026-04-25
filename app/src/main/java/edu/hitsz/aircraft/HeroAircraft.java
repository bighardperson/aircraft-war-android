package edu.hitsz.aircraft;

import java.util.List;

import edu.hitsz.BulletStrategy.Directshoot;
import edu.hitsz.BulletStrategy.Strategy;
import edu.hitsz.application.ImageManager;
import edu.hitsz.application.Main;
import edu.hitsz.bullet.BaseBullet;

public class HeroAircraft extends AbstractAircraft {
    private static final int INITIAL_POWER = 30;
    private static final int INITIAL_HP = 1000;
    private static final int INITIAL_SHIELD = 200;
    private static final int MAX_SHIELD = 200;
    private static final int SHIELD_REGEN_DELAY_MS = 5000;
    private static final int SHIELD_REGEN_RATE = 10;

    private static HeroAircraft instance;

    private final int playerId;
    private Strategy bulletStrategy;
    private int shootNum = 1;
    private int power = INITIAL_POWER;
    private int direction = -1;
    private int bulletEnhanceTime = 0;
    private int originalShootNum = 1;

    // Shield system
    private int shield = INITIAL_SHIELD;
    private long lastDamageTime = 0;

    // Dodge state
    private boolean invincible = false;

    // Bomb count
    private int bombCount = 3;

    // Weapon name for display
    private String currentWeaponName = "直射";

    private HeroAircraft(int locationX, int locationY, int speedX, int speedY, int hp, int playerId) {
        super(locationX, locationY, speedX, speedY, hp);
        this.playerId = playerId;
        this.bulletStrategy = new Directshoot();
        this.shootNum = 1;
        this.power = INITIAL_POWER;
        this.direction = -1;
    }

    /** Single-player singleton instance (backward compatible) */
    public static synchronized HeroAircraft getInstance() {
        if (instance == null) {
            int heroHeight = ImageManager.HERO_IMAGE == null ? 100 : ImageManager.HERO_IMAGE.getHeight();
            instance = new HeroAircraft(
                    Main.WINDOW_WIDTH / 2,
                    Main.WINDOW_HEIGHT - heroHeight,
                    0,
                    0,
                    INITIAL_HP,
                    0
            );
        }
        return instance;
    }

    public static synchronized void resetInstance() {
        instance = null;
    }

    /** Factory method for multiplayer: creates a new hero without singleton constraints */
    public static HeroAircraft createHero(int playerId, int x, int y) {
        return new HeroAircraft(x, y, 0, 0, INITIAL_HP, playerId);
    }

    public int getPlayerId() {
        return playerId;
    }

    @Override
    public android.graphics.Bitmap getImage() {
        if (image == null) {
            if (playerId == 1) {
                image = ImageManager.HERO_P2_IMAGE;
            } else {
                image = ImageManager.HERO_IMAGE;
            }
        }
        return image;
    }

    @Override
    public void forward() {
    }

    @Override
    public int getHp() {
        return hp;
    }

    @Override
    public void decreaseHp(int decrease) {
        if (invincible) return;
        if (shield > 0) {
            shield -= decrease;
            if (shield < 0) {
                hp += shield;
                shield = 0;
            }
        } else {
            hp -= decrease;
        }
        lastDamageTime = System.currentTimeMillis();
        if (hp <= 0) {
            hp = 0;
            vanish();
        }
    }

    public void increaseHp(int amount) {
        hp = Math.min(hp + amount, maxHp);
    }

    public void updateBulletEnhanceTime(int timeInterval) {
        if (bulletEnhanceTime <= 0) {
            return;
        }
        bulletEnhanceTime -= timeInterval;
        if (bulletEnhanceTime <= 0) {
            shootNum = originalShootNum;
        }
    }

    // Shield methods
    public int getShield() {
        return shield;
    }

    public int getMaxShield() {
        return MAX_SHIELD;
    }

    public void fullShield() {
        shield = MAX_SHIELD;
    }

    public void updateShieldRegen(long currentTimeMs, int timeInterval) {
        if (shield >= MAX_SHIELD) return;
        if (currentTimeMs - lastDamageTime > SHIELD_REGEN_DELAY_MS) {
            shield = Math.min(shield + (SHIELD_REGEN_RATE * timeInterval) / 1000, MAX_SHIELD);
        }
    }

    // Dodge / invincibility
    public void setInvincible(boolean invincible) {
        this.invincible = invincible;
    }

    public boolean isInvincible() {
        return invincible;
    }

    // Bomb
    public void setBombCount(int count) {
        this.bombCount = Math.max(0, count);
    }

    public int getBombCount() {
        return bombCount;
    }

    public void addBomb(int amount) {
        this.bombCount += amount;
    }

    // Weapon
    public void setCurrentWeaponName(String name) {
        this.currentWeaponName = name;
    }

    public String getCurrentWeaponName() {
        return currentWeaponName;
    }

    @Override
    public int getShootNum() {
        return shootNum;
    }

    @Override
    public void setShootNum(int shootNum) {
        this.shootNum = shootNum;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public void setBulletStrategy(Strategy strategy) {
        this.bulletStrategy = strategy;
    }

    public Strategy getBulletStrategy() {
        return bulletStrategy;
    }

    @Override
    public int getPower() {
        return power;
    }

    @Override
    public void setPower(int power) {
        this.power = power;
    }

    @Override
    public int getDirection() {
        return direction;
    }

    @Override
    public void setDirection(int direction) {
        this.direction = direction;
    }

    @Override
    public List<BaseBullet> shoot() {
        if (bulletStrategy == null) {
            return null;
        }
        return bulletStrategy.shoot(this);
    }

    public void setHp(int hp) {
        this.hp = hp;
        this.maxHp = hp;
    }
}
