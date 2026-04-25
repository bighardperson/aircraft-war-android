package edu.hitsz.factory;

import edu.hitsz.prop.BulletPlusProp;

public class BulletPlusPropFactory implements PropFactory {

    @Override
    public BulletPlusProp createProp(int locationX, int locationY, int speedX, int speedY) {
        return new BulletPlusProp(locationX, locationY, speedX, speedY);
    }
}
