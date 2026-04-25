package edu.hitsz.ability;

import edu.hitsz.application.Game;

/**
 * 炸弹能力：释放时全屏伤害，清除所有敌方子弹。
 */
public class BombAbility extends AbstractAbility {
    private static final int BOMB_COOLDOWN_MS = 1000;
    private static final int BOMB_DURATION_MS = 0;

    private int bombCount = 3;
    private Game game;

    public BombAbility(Game game) {
        super(BOMB_COOLDOWN_MS, BOMB_DURATION_MS);
        this.game = game;
    }

    public void addBombs(int count) {
        bombCount = Math.max(0, bombCount + count);
    }

    public int getBombCount() {
        return bombCount;
    }

    public boolean hasBomb() {
        return bombCount > 0;
    }

    @Override
    public boolean canUse(long currentTimeMs) {
        return bombCount > 0 && super.canUse(currentTimeMs);
    }

    @Override
    protected void onActivate() {
        if (bombCount > 0) {
            bombCount--;
            if (game != null) {
                game.triggerBombEffect();
            }
        }
    }

    public void setGame(Game game) {
        this.game = game;
    }
}
