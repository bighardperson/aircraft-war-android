package edu.hitsz.prop;

import android.graphics.Bitmap;

import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.application.Game;
import edu.hitsz.application.ImageManager;

/**
 * 护盾道具：拾取后恢复英雄护盾到最大值。
 */
public class ShieldProp extends BaseProp {
    private static Bitmap image;

    public ShieldProp(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public Bitmap getImage() {
        image = ImageManager.get(ShieldProp.class.getName());
        return image;
    }

    @Override
    public void effect(Game game, HeroAircraft target) {
        game.playSupplyEffect();
        if (target != null) {
            target.fullShield();
        }
    }
}
