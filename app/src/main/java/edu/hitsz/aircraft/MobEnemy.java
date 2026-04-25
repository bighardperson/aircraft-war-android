package edu.hitsz.aircraft;

import edu.hitsz.BulletStrategy.Directshoot;
import edu.hitsz.application.Game;
import edu.hitsz.application.Main;

public class MobEnemy extends AbstractEnemy {
    public MobEnemy(int locationX, int locationY, int speedX, int speedY, int hp, int score) {
        super(locationX, locationY, speedX, speedY, hp, score, new Directshoot());
    }

    @Override
    public void forward() {
        locationX += speedX;
        locationY += speedY;
        if (locationY >= Main.WINDOW_HEIGHT) {
            vanish();
        }
    }

    @Override
    public void onExplosion() {
        decreaseHp(10_000_000);
    }
}
