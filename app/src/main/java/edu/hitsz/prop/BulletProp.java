package edu.hitsz.prop;

import android.graphics.Bitmap;

import edu.hitsz.BulletStrategy.Directshoot;
import edu.hitsz.BulletStrategy.Scattershoot;
import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.application.Game;
import edu.hitsz.application.ImageManager;

public class BulletProp extends BaseProp {
    private static Bitmap image = ImageManager.get(BulletProp.class.getName());

    private final int duration = 5000;

    public BulletProp(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public Bitmap getImage() {
        image = ImageManager.get(BulletProp.class.getName());
        return image;
    }

    @Override
    public void effect(Game game, HeroAircraft target) {
        game.playSupplyEffect();
        if (game.isRoundShotModeActive()) {
            return;
        }
        target.setShootNum(3);
        target.setBulletStrategy(new Scattershoot());
        final int originalNum = target.getShootNum();
        new Thread(() -> {
            try {
                Thread.sleep(duration);
                if (game.isRoundShotModeActive()) {
                    return;
                }
                if (target.getBulletStrategy() instanceof Scattershoot) {
                    target.setShootNum(1);
                    target.setBulletStrategy(new Directshoot());
                }
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }, "bullet-prop-reset").start();
    }
}
