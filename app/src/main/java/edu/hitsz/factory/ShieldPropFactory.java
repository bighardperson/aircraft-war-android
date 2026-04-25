package edu.hitsz.factory;

import edu.hitsz.prop.ShieldProp;

public class ShieldPropFactory implements PropFactory {

    @Override
    public ShieldProp createProp(int locationX, int locationY, int speedX, int speedY) {
        return new ShieldProp(locationX, locationY, speedX, speedY);
    }
}
