package edu.hitsz.application;

import android.content.Context;

import edu.hitsz.difficulty_setting.SimpleDifficulty;

public class EasyGame extends Game {
    public EasyGame(Context context) {
        super(context, new SimpleDifficulty(), true, null, false, true, null);
    }
}
