package edu.hitsz.bullet;

import edu.hitsz.ObserverPattern.ExplosionObserver;

public class EnemyBullet extends BaseBullet implements ExplosionObserver {
    public EnemyBullet(int locationX, int locationY, int speedX, int speedY, int power) {
        super(locationX, locationY, speedX, speedY, power);
    }

    @Override
    public void onExplosion() {
        vanish();
    }
}
