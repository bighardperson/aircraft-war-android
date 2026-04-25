package edu.hitsz.prop;

import android.graphics.Bitmap;

import edu.hitsz.BulletStrategy.Directshoot;
import edu.hitsz.BulletStrategy.Scattershoot;
import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.application.Game;
import edu.hitsz.application.ImageManager;

/**
 * 散射武器道具：切换英雄武器为散射，持续一段时间后恢复。
 */
public class ScatterProp extends BaseProp {
    private static Bitmap image;
    private final int duration = 5000;

    public ScatterProp(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public Bitmap getImage() {
        image = ImageManager.get(ScatterProp.class.getName());
        return image;
    }

    @Override
    public void effect(Game game, HeroAircraft target) {
        game.playSupplyEffect();
        if (game.isRoundShotModeActive()) {
            return;
        }
        target.setBulletStrategy(new Scattershoot());
        target.setCurrentWeaponName("散射");
        new Thread(() -> {
            try {
                Thread.sleep(duration);
                if (game.isRoundShotModeActive()) {
                    return;
                }
                if (target.getBulletStrategy() instanceof Scattershoot) {
                    target.setBulletStrategy(new Directshoot());
                    target.setCurrentWeaponName("直射");
                }
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }, "scatter-prop-reset").start();
    }
}
