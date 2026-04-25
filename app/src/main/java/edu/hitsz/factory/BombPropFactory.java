package edu.hitsz.factory;

import edu.hitsz.application.Game;
import edu.hitsz.prop.BombProp;

public class BombPropFactory implements PropFactory {
    private final Game game;

    public BombPropFactory(Game game) {
        this.game = game;
    }

    @Override
    public BombProp createProp(int locationX, int locationY, int speedX, int speedY) {
        return new BombProp(locationX, locationY, speedX, speedY);
    }
}
