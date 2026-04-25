package edu.hitsz.ability;

/**
 * 闪避能力：双击触发，短时间内无敌并提升移速。
 */
public class DodgeAbility extends AbstractAbility {
    private static final int DODGE_COOLDOWN_MS = 30000;
    private static final int DODGE_DURATION_MS = 2000;

    private boolean invincible = false;

    public DodgeAbility() {
        super(DODGE_COOLDOWN_MS, DODGE_DURATION_MS);
    }

    @Override
    protected void onActivate() {
        invincible = true;
    }

    @Override
    protected void onDeactivate() {
        invincible = false;
    }

    public boolean isInvincible() {
        return invincible;
    }

    public boolean canDodge(long currentTimeMs) {
        return canUse(currentTimeMs);
    }
}
