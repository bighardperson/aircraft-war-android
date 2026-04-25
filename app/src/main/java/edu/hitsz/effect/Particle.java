package edu.hitsz.effect;

import android.graphics.Color;

import java.util.Random;

/**
 * 粒子对象：用于爆炸等视觉特效。
 */
public class Particle {
    private static final Random random = new Random();
    private static final int[] COLORS = {Color.RED, Color.YELLOW, Color.rgb(255, 165, 0), Color.WHITE};

    private float x, y;
    private float speedX, speedY;
    private int color;
    private int lifetime;
    private int elapsed;
    private float size;

    public Particle(float x, float y, float speedX, float speedY) {
        this.x = x;
        this.y = y;
        this.speedX = speedX;
        this.speedY = speedY;
        this.color = COLORS[random.nextInt(COLORS.length)];
        this.lifetime = 300 + random.nextInt(300);
        this.elapsed = 0;
        this.size = 2 + random.nextInt(4);
    }

    public void tick(int deltaMs) {
        x += speedX * deltaMs / 16;
        y += speedY * deltaMs / 16;
        speedY += 0.1f * deltaMs / 16;
        elapsed += deltaMs;
    }

    public boolean isAlive() {
        return elapsed < lifetime;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public int getColor() {
        float alpha = 1.0f - (float) elapsed / lifetime;
        return Color.argb((int) (alpha * 255), Color.red(color), Color.green(color), Color.blue(color));
    }

    public float getSize() {
        return size * (1.0f - (float) elapsed / lifetime);
    }
}
