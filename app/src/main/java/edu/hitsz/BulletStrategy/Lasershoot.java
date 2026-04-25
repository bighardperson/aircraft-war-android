package edu.hitsz.BulletStrategy;

import java.util.LinkedList;
import java.util.List;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.bullet.HeroBullet;

/**
 * 激光射击策略：从英雄位置发射一道高速直线激光，伤害高。
 */
public class Lasershoot implements Strategy {
    private static final int BULLET_SPEED = 35;

    @Override
    public List<BaseBullet> shoot(AbstractAircraft aircraft) {
        List<BaseBullet> result = new LinkedList<>();
        int x = aircraft.getLocationX();
        int y = aircraft.getLocationY() + aircraft.getDirection() * 2;
        int speedY = aircraft.getDirection() * BULLET_SPEED;

        BaseBullet bullet;
        if (aircraft instanceof HeroAircraft) {
            bullet = new HeroBullet(x, y, 0, speedY, aircraft.getPower() * 2);
        } else {
            bullet = new EnemyBullet(x, y, 0, speedY, aircraft.getPower() * 2);
        }
        result.add(bullet);
        return result;
    }
}
