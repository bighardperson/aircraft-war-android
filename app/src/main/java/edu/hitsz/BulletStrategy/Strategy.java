package edu.hitsz.BulletStrategy;

import java.util.List;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.bullet.BaseBullet;

public interface Strategy {
    List<BaseBullet> shoot(AbstractAircraft aircraft);
}
