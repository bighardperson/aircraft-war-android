package edu.hitsz.prop;

import android.graphics.Bitmap;

import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.application.Game;
import edu.hitsz.application.ImageManager;

public class BloodProp extends BaseProp {
    private static Bitmap image = ImageManager.get(BloodProp.class.getName());

    private final int bloodAmount = 100;

    public BloodProp(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public Bitmap getImage() {
        image = ImageManager.get(BloodProp.class.getName());
        return image;
    }

    @Override
    public void effect(Game game, HeroAircraft target) {
        game.playSupplyEffect();
        target.increaseHp(bloodAmount);
    }
}
