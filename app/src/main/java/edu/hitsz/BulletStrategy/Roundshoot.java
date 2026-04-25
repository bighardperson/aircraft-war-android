package edu.hitsz.BulletStrategy;

import java.util.LinkedList;
import java.util.List;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.bullet.HeroBullet;

public class Roundshoot implements Strategy {
    private static final int HERO_BULLET_SPEED = Directshoot.BULLET_SPEED;
    private static final int ENEMY_BULLET_SPEED = 14;

    @Override
    public List<BaseBullet> shoot(AbstractAircraft aircraft) {
        List<BaseBullet> result = new LinkedList<>();
        int x = aircraft.getLocationX();
        int y = aircraft.getLocationY() + aircraft.getDirection() * 2;
        int bulletCount = Math.max(aircraft.getShootNum(), 20);
        double angleStep = 2 * Math.PI / bulletCount;
        int bulletSpeed = aircraft instanceof HeroAircraft ? HERO_BULLET_SPEED : ENEMY_BULLET_SPEED;

        for (int i = 0; i < bulletCount; i++) {
            double angle = angleStep * i;
            int speedX = (int) Math.round(bulletSpeed * Math.cos(angle));
            int speedY = (int) Math.round(bulletSpeed * Math.sin(angle));
            if (speedX == 0 && speedY == 0) {
                speedY = aircraft.getDirection() == 0 ? 1 : aircraft.getDirection();
            }

            BaseBullet bullet;
            if (aircraft instanceof HeroAircraft) {
                bullet = new HeroBullet(x, y, speedX, speedY, aircraft.getPower());
            } else {
                bullet = new EnemyBullet(x, y, speedX, speedY, aircraft.getPower());
            }
            result.add(bullet);
        }
        return result;
    }
}
