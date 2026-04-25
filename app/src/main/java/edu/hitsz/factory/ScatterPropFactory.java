package edu.hitsz.factory;

import edu.hitsz.prop.ScatterProp;

public class ScatterPropFactory implements PropFactory {

    @Override
    public ScatterProp createProp(int locationX, int locationY, int speedX, int speedY) {
        return new ScatterProp(locationX, locationY, speedX, speedY);
    }
}
