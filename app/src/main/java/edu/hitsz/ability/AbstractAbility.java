package edu.hitsz.ability;

/**
 * 能力系统抽象基类：定义冷却、激活、持续时间等通用行为。
 */
public abstract class AbstractAbility {
    protected final int cooldownMs;
    protected final int durationMs;
    protected long lastUsedTime = 0;
    protected boolean isActive = false;
    protected long activationTime = 0;

    public AbstractAbility(int cooldownMs, int durationMs) {
        this.cooldownMs = cooldownMs;
        this.durationMs = durationMs;
    }

    public boolean canUse(long currentTimeMs) {
        return !isActive && (currentTimeMs - lastUsedTime) >= cooldownMs;
    }

    public void activate(long currentTimeMs) {
        if (!canUse(currentTimeMs)) return;
        isActive = true;
        activationTime = currentTimeMs;
        lastUsedTime = currentTimeMs;
        onActivate();
    }

    public void tick(long currentTimeMs) {
        if (isActive && (currentTimeMs - activationTime) >= durationMs) {
            isActive = false;
            onDeactivate();
        }
    }

    public float getCooldownProgress(long currentTimeMs) {
        long elapsed = currentTimeMs - lastUsedTime;
        if (elapsed >= cooldownMs) return 1.0f;
        return (float) elapsed / cooldownMs;
    }

    public boolean isActive() {
        return isActive;
    }

    public int getCooldownMs() {
        return cooldownMs;
    }

    public int getDurationMs() {
        return durationMs;
    }

    protected abstract void onActivate();

    protected void onDeactivate() {
    }
}
