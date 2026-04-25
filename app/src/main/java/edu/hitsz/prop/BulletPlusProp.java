package edu.hitsz.prop;

import android.graphics.Bitmap;

import edu.hitsz.BulletStrategy.Directshoot;
import edu.hitsz.BulletStrategy.Roundshoot;
import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.application.Game;
import edu.hitsz.application.ImageManager;

public class BulletPlusProp extends BaseProp {
    private static Bitmap image = ImageManager.get(BulletPlusProp.class.getName());

    private final int duration = 5000;

    public BulletPlusProp(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public Bitmap getImage() {
        image = ImageManager.get(BulletPlusProp.class.getName());
        return image;
    }

    @Override
    public void effect(Game game, HeroAircraft target) {
        game.playSupplyEffect();
        if (game.isRoundShotModeActive()) {
            return;
        }
        int roundShotToken = game.activateRoundShotMode();
        target.setBulletStrategy(new Roundshoot());
        target.setCurrentWeaponName("环形");
        new Thread(() -> {
            try {
                Thread.sleep(duration);
                if (game.deactivateRoundShotMode(roundShotToken)) {
                    target.setBulletStrategy(new Directshoot());
                    target.setCurrentWeaponName("直射");
                }
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }, "bullet-plus-prop-reset").start();
    }
}
