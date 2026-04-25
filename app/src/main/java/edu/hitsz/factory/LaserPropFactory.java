package edu.hitsz.factory;

import edu.hitsz.prop.LaserProp;

public class LaserPropFactory implements PropFactory {

    @Override
    public LaserProp createProp(int locationX, int locationY, int speedX, int speedY) {
        return new LaserProp(locationX, locationY, speedX, speedY);
    }
}
