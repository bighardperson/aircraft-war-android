package edu.hitsz.BulletStrategy;

import java.util.LinkedList;
import java.util.List;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.bullet.HeroBullet;

public class Scattershoot implements Strategy {
    private static final int BASE_BULLET_SPEED = 28;
    private static final int SCATTER_OFFSET = 4;

    @Override
    public List<BaseBullet> shoot(AbstractAircraft aircraft) {
        List<BaseBullet> result = new LinkedList<>();
        int x = aircraft.getLocationX();
        int y = aircraft.getLocationY() + aircraft.getDirection() * 2;
        int speedX = 0;
        int speedY = aircraft.getSpeedY() + aircraft.getDirection() * BASE_BULLET_SPEED;

        for (int i = 0; i < aircraft.getShootNum(); i++) {
            double angle = (i - (aircraft.getShootNum() - 1) / 2.0) * Math.PI / 6;
            int scatterSpeedX = (int) Math.round(speedX + SCATTER_OFFSET * Math.sin(angle));
            int scatterSpeedY = (int) Math.round(speedY * Math.cos(angle));

            BaseBullet bullet;
            int offset = (i * 2 - aircraft.getShootNum() + 1) * 10;
            if (aircraft instanceof HeroAircraft) {
                bullet = new HeroBullet(x + offset, y, scatterSpeedX, scatterSpeedY, aircraft.getPower());
            } else {
                bullet = new EnemyBullet(x + offset, y, scatterSpeedX, scatterSpeedY, aircraft.getPower());
            }
            result.add(bullet);
        }
        return result;
    }
}
