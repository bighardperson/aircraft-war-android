package edu.hitsz.prop;

import android.graphics.Bitmap;

import edu.hitsz.BulletStrategy.Directshoot;
import edu.hitsz.BulletStrategy.Lasershoot;
import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.application.Game;
import edu.hitsz.application.ImageManager;

/**
 * 激光武器道具：切换英雄武器为激光，持续一段时间后恢复。
 */
public class LaserProp extends BaseProp {
    private static Bitmap image;
    private final int duration = 6000;

    public LaserProp(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public Bitmap getImage() {
        image = ImageManager.get(LaserProp.class.getName());
        return image;
    }

    @Override
    public void effect(Game game, HeroAircraft target) {
        game.playSupplyEffect();
        if (game.isRoundShotModeActive()) {
            return;
        }
        target.setBulletStrategy(new Lasershoot());
        target.setCurrentWeaponName("激光");
        new Thread(() -> {
            try {
                Thread.sleep(duration);
                if (game.isRoundShotModeActive()) {
                    return;
                }
                if (target.getBulletStrategy() instanceof Lasershoot) {
                    target.setBulletStrategy(new Directshoot());
                    target.setCurrentWeaponName("直射");
                }
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }, "laser-prop-reset").start();
    }
}
