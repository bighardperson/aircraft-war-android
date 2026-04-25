package edu.hitsz.prop;

import java.util.ArrayList;
import java.util.List;

import edu.hitsz.ObserverPattern.ExplosionObserver;
import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.application.Game;
import edu.hitsz.application.Main;
import edu.hitsz.basic.AbstractFlyingObject;

public abstract class BaseProp extends AbstractFlyingObject {
    private final List<ExplosionObserver> observers = new ArrayList<>();

    public BaseProp(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public void forward() {
        super.forward();
        if (locationY >= Main.WINDOW_HEIGHT) {
            vanish();
        }
    }

    public abstract void effect(Game game, HeroAircraft target);

    public void registerObserver(ExplosionObserver observer) {
        observers.add(observer);
    }

    public void notifyObservers() {
        for (ExplosionObserver observer : observers) {
            observer.onExplosion();
        }
    }
}
