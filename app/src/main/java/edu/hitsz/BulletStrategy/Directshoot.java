package edu.hitsz.BulletStrategy;

import java.util.LinkedList;
import java.util.List;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.bullet.HeroBullet;

public class Directshoot implements Strategy {
    public static final int BULLET_SPEED = 42;

    @Override
    public List<BaseBullet> shoot(AbstractAircraft aircraft) {
        List<BaseBullet> result = new LinkedList<>();
        int x = aircraft.getLocationX();
        int y = aircraft.getLocationY() + aircraft.getDirection() * 2;
        int speedX = 0;
        int speedY = aircraft.getSpeedY() + aircraft.getDirection() * BULLET_SPEED;

        for (int i = 0; i < aircraft.getShootNum(); i++) {
            int offset = (i * 2 - aircraft.getShootNum() + 1) * 10;
            BaseBullet bullet;
            if (aircraft instanceof HeroAircraft) {
                bullet = new HeroBullet(x + offset, y, speedX, speedY, aircraft.getPower());
            } else {
                bullet = new EnemyBullet(x + offset, y, speedX, speedY, aircraft.getPower());
            }
            result.add(bullet);
        }
        return result;
    }
}
