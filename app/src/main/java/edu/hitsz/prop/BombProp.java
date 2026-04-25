package edu.hitsz.prop;

import android.graphics.Bitmap;

import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.application.Game;
import edu.hitsz.application.ImageManager;

public class BombProp extends BaseProp {
    private static Bitmap image = ImageManager.get(BombProp.class.getName());

    public BombProp(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public Bitmap getImage() {
        image = ImageManager.get(BombProp.class.getName());
        return image;
    }

    @Override
    public void effect(Game game, HeroAircraft target) {
        game.playBombEffect();
        notifyObservers();
    }
}
