package edu.hitsz.effect;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 爆炸效果管理器：在指定位置生成一组粒子。
 */
public class ExplosionEffect {
    private static final Random random = new Random();
    private static final int PARTICLE_COUNT = 20;
    private static final float MAX_SPEED = 6;

    private final List<Particle> particles = new ArrayList<>();

    public void spawn(float x, float y) {
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            float angle = (float) (2 * Math.PI * i / PARTICLE_COUNT) + random.nextFloat() * 0.5f;
            float speed = (float) random.nextFloat() * MAX_SPEED + 2;
            float speedX = (float) Math.cos(angle) * speed;
            float speedY = (float) Math.sin(angle) * speed;
            particles.add(new Particle(x, y, speedX, speedY));
        }
    }

    public void tick(int deltaMs) {
        for (int i = particles.size() - 1; i >= 0; i--) {
            particles.get(i).tick(deltaMs);
            if (!particles.get(i).isAlive()) {
                particles.remove(i);
            }
        }
    }

    public List<Particle> getParticles() {
        return particles;
    }

    public void clear() {
        particles.clear();
    }
}
