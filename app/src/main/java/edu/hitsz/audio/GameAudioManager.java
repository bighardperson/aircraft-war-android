package edu.hitsz.audio;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import edu.hitsz.R;

public class GameAudioManager {
    private enum BackgroundTrack {
        NONE,
        NORMAL,
        BOSS
    }

    private final Context appContext;
    private final boolean enabled;
    private final SoundPool soundPool;
    private final Set<Integer> loadedSoundIds = Collections.synchronizedSet(new HashSet<>());

    private final int bulletHitSoundId;
    private final int bombExplosionSoundId;
    private final int supplySoundId;
    private final int gameOverSoundId;

    private MediaPlayer normalBgmPlayer;
    private MediaPlayer bossBgmPlayer;
    private BackgroundTrack activeTrack = BackgroundTrack.NONE;
    private boolean released = false;

    public GameAudioManager(Context context, boolean enabled) {
        this.appContext = context.getApplicationContext();
        this.enabled = enabled;

        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setAudioAttributes(audioAttributes)
                .setMaxStreams(4)
                .build();
        soundPool.setOnLoadCompleteListener((pool, sampleId, status) -> {
            if (status == 0) {
                loadedSoundIds.add(sampleId);
            }
        });

        bulletHitSoundId = soundPool.load(appContext, R.raw.bullet_hit, 1);
        bombExplosionSoundId = soundPool.load(appContext, R.raw.bomb_explosion, 1);
        supplySoundId = soundPool.load(appContext, R.raw.get_supply, 1);
        gameOverSoundId = soundPool.load(appContext, R.raw.game_over, 1);
    }

    public void playNormalBgm() {
        if (!canPlay()) {
            return;
        }
        if (activeTrack != BackgroundTrack.NORMAL) {
            pausePlayer(bossBgmPlayer);
        }
        MediaPlayer player = ensureNormalBgmPlayer();
        if (player != null && !player.isPlaying()) {
            player.start();
        }
        activeTrack = BackgroundTrack.NORMAL;
    }

    public void playBossBgm() {
        if (!canPlay()) {
            return;
        }
        if (activeTrack != BackgroundTrack.BOSS) {
            pausePlayer(normalBgmPlayer);
            resetPlayerPosition(ensureBossBgmPlayer());
        }
        MediaPlayer player = ensureBossBgmPlayer();
        if (player != null && !player.isPlaying()) {
            player.start();
        }
        activeTrack = BackgroundTrack.BOSS;
    }

    public void pauseBackgroundMusic() {
        if (released) {
            return;
        }
        pausePlayer(normalBgmPlayer);
        pausePlayer(bossBgmPlayer);
    }

    public void handleGameOver() {
        if (!canPlay()) {
            return;
        }
        pausePlayer(normalBgmPlayer);
        pausePlayer(bossBgmPlayer);
        resetPlayerPosition(normalBgmPlayer);
        resetPlayerPosition(bossBgmPlayer);
        activeTrack = BackgroundTrack.NONE;
        playEffect(gameOverSoundId);
    }

    public void playBulletHitEffect() {
        playEffect(bulletHitSoundId);
    }

    public void playBombEffect() {
        playEffect(bombExplosionSoundId);
    }

    public void playSupplyEffect() {
        playEffect(supplySoundId);
    }

    public void playGameOverEffect() {
        playEffect(gameOverSoundId);
    }

    public void release() {
        if (released) {
            return;
        }
        pauseBackgroundMusic();
        releasePlayer(normalBgmPlayer);
        releasePlayer(bossBgmPlayer);
        normalBgmPlayer = null;
        bossBgmPlayer = null;
        soundPool.release();
        loadedSoundIds.clear();
        activeTrack = BackgroundTrack.NONE;
        released = true;
    }

    private boolean canPlay() {
        return enabled && !released;
    }

    private void playEffect(int soundId) {
        if (!canPlay() || !loadedSoundIds.contains(soundId)) {
            return;
        }
        soundPool.play(soundId, 1.0f, 1.0f, 1, 0, 1.0f);
    }

    private MediaPlayer ensureNormalBgmPlayer() {
        if (normalBgmPlayer == null) {
            normalBgmPlayer = MediaPlayer.create(appContext, R.raw.bgm);
            if (normalBgmPlayer != null) {
                normalBgmPlayer.setLooping(true);
            }
        }
        return normalBgmPlayer;
    }

    private MediaPlayer ensureBossBgmPlayer() {
        if (bossBgmPlayer == null) {
            bossBgmPlayer = MediaPlayer.create(appContext, R.raw.bgm_boss);
            if (bossBgmPlayer != null) {
                bossBgmPlayer.setLooping(true);
            }
        }
        return bossBgmPlayer;
    }

    private void pausePlayer(MediaPlayer player) {
        if (player != null && player.isPlaying()) {
            player.pause();
        }
    }

    private void resetPlayerPosition(MediaPlayer player) {
        if (player != null) {
            player.seekTo(0);
        }
    }

    private void releasePlayer(MediaPlayer player) {
        if (player != null) {
            player.release();
        }
    }
}
