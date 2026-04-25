package edu.hitsz.aircraft;

import java.util.List;

import edu.hitsz.BulletStrategy.Strategy;
import edu.hitsz.bullet.BaseBullet;

public abstract class AbstractEnemy extends AbstractAircraft {
    protected Strategy bulletStrategy;

    public AbstractEnemy(int locationX, int locationY, int speedX, int speedY, int hp, int score, Strategy strategy) {
        super(locationX, locationY, speedX, speedY, hp, score, strategy);
        this.bulletStrategy = strategy;
        super.setStrategy(strategy);
    }

    public void setBulletStrategy(Strategy strategy) {
        this.bulletStrategy = strategy;
        super.setStrategy(strategy);
    }

    @Override
    public List<BaseBullet> shoot() {
        return super.shoot();
    }

    @Override
    public abstract void forward();
}
