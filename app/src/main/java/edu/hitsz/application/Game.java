package edu.hitsz.application;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import androidx.annotation.NonNull;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import edu.hitsz.BulletStrategy.Directshoot;
import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.aircraft.AbstractEnemy;
import edu.hitsz.aircraft.BossEnemy;
import edu.hitsz.aircraft.EliteEnemy;
import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.aircraft.KamikazeEnemy;
import edu.hitsz.aircraft.MobEnemy;
import edu.hitsz.aircraft.SniperEnemy;
import edu.hitsz.aircraft.SuperElite;
import edu.hitsz.aircraft.TankEnemy;
import edu.hitsz.basic.AbstractFlyingObject;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.difficulty_setting.AbstractDifficulty;
import edu.hitsz.R;
import edu.hitsz.audio.GameAudioManager;
import edu.hitsz.ability.DodgeAbility;
import edu.hitsz.ability.BombAbility;
import edu.hitsz.achievement.Achievement;
import edu.hitsz.achievement.AchievementManager;
import edu.hitsz.combo.ComboManager;
import edu.hitsz.effect.ExplosionEffect;
import edu.hitsz.effect.Particle;
import edu.hitsz.factory.BloodPropFactory;
import edu.hitsz.factory.BombPropFactory;
import edu.hitsz.factory.BossEnemyFactory;
import edu.hitsz.factory.BulletPlusPropFactory;
import edu.hitsz.factory.BulletPropFactory;
import edu.hitsz.factory.EliteEnemyFactory;
import edu.hitsz.factory.EnemyFactory;
import edu.hitsz.factory.KamikazeFactory;
import edu.hitsz.factory.MobEnemyFactory;
import edu.hitsz.factory.PropFactory;
import edu.hitsz.factory.ScatterPropFactory;
import edu.hitsz.factory.ShieldPropFactory;
import edu.hitsz.factory.SniperFactory;
import edu.hitsz.factory.SuperEliteFactory;
import edu.hitsz.factory.TankFactory;
import edu.hitsz.factory.LaserPropFactory;
import edu.hitsz.prop.BaseProp;

public class Game extends SurfaceView implements SurfaceHolder.Callback, Runnable {
    private static final int INITIAL_MOB_HP = 30;
    private static final int INITIAL_ELITE_HP = 70;
    private static final int INITIAL_SUPER_ELITE_HP = 120;
    private static final int INITIAL_KAMIKAZE_HP = 15;
    private static final int INITIAL_SNIPER_HP = 60;
    private static final int INITIAL_TANK_HP = 200;
    private static final int ROUND_SHOT_HERO_CYCLE_DURATION = 360;
    private static final DateTimeFormatter GAME_OVER_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static final int MSG_GAME_OVER = 1001;
    public static final int MSG_IMMEDIATE_EXIT = 1002;
    public static final String KEY_SCORE = "score";
    public static final String KEY_MODE = "mode";
    public static final String KEY_TIME = "time";

    public static int score = 0;

    private final SurfaceHolder surfaceHolder;
    private final Random random = new Random();
    private final Paint hudPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shieldPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint comboPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint overlayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint overlayTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bossBarBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bossBarFgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bossBarTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint enemyHpBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint enemyHpFgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint enemyHpTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint warningPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint flashPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final AbstractDifficulty difficulty;
    private final GameAudioManager audioManager;
    private final Handler activityHandler;

    // New systems
    private final ComboManager comboManager = new ComboManager();
    private final AchievementManager achievementManager = new AchievementManager();
    private final ExplosionEffect explosionEffect = new ExplosionEffect();
    private DodgeAbility dodgeAbility = new DodgeAbility();
    private BombAbility bombAbility;

    private Thread gameThread;
    private volatile boolean running = false;
    private boolean initialized = false;

    private HeroAircraft heroAircraft;
    private List<AbstractAircraft> enemyAircrafts;
    private List<BaseBullet> heroBullets;
    private List<BaseBullet> enemyBullets;
    private List<BaseProp> props;

    private EnemyFactory mobEnemyFactory;
    private EnemyFactory eliteEnemyFactory;
    private EnemyFactory superEliteFactory;
    private EnemyFactory bossEnemyFactory;
    private EnemyFactory kamikazeFactory;
    private EnemyFactory sniperFactory;
    private EnemyFactory tankFactory;
    private PropFactory bloodPropFactory;
    private PropFactory bombPropFactory;
    private PropFactory bulletPropFactory;
    private PropFactory bulletPlusPropFactory;
    private PropFactory shieldPropFactory;
    private PropFactory scatterPropFactory;
    private PropFactory laserPropFactory;

    private int timeInterval = 40;
    private boolean highFpsMode = false;
    private int time = 0;
    private int backGroundTop = 0;

    // Game state
    private boolean bossAlive = false;
    private int bossScoreThreshold = 3000;
    private boolean enableDynamicDifficulty = false;
    private int difficultyIncreaseInterval = 10000;
    private int lastDifficultyIncreaseTime = 0;
    private double eliteProbabilityBonus = 0.0;
    private double enemyHpMultiplier = 1.0;
    private int enemyMaxNumber = 5;
    private boolean gameOverFlag = false;
    private String gameModeName = "Easy";

    // Cycle timers
    private int heroCycleDuration = 300;
    private int baseHeroCycleDuration = 300;
    private int heroCycleTime = 0;
    private int eliteCycleDuration = 1200;
    private int eliteCycleTime = 0;
    private int mobCycleDuration = 1200;
    private int mobCycleTime = 0;
    private int enemyGenerateCycleDuration = 1200;
    private int enemyGenerateCycleTime = 0;
    private int roundShotModeToken = 0;
    private boolean roundShotModeActive = false;

    // New state: stage
    private int stage = 1;
    private int bossKillCount = 0;

    // New state: screen shake
    private boolean screenShakeActive = false;
    private int screenShakeTime = 0;
    private static final int SCREEN_SHAKE_DURATION = 200;
    private int shakeOffsetX = 0;
    private int shakeOffsetY = 0;

    // New state: pause
    private boolean paused = false;
    private long lastTouchTime = 0;

    // New state: flash tracking
    private List<AbstractFlyingObject> flashingObjects = new LinkedList<>();
    private long flashTime = 0;
    private static final int FLASH_DURATION = 200;

    // Background tint for stage changes
    private int stageBgTint = 0;

    // Multiplayer
    private boolean isMultiplayer = false;
    private boolean isHost = true;
    private List<HeroAircraft> heroAircrafts = new LinkedList<>();
    private edu.hitsz.network.GameNetworkSession.HostSession hostSession;
    private edu.hitsz.network.GameNetworkSession.ClientSession clientSession;
    private int stateSendCounter = 0;

    // Per-player round shot tokens for multiplayer
    private Map<Integer, Integer> roundShotModeTokens = new java.util.HashMap<>();
    private Map<Integer, Boolean> roundShotModeActivePerPlayer = new java.util.HashMap<>();

    public Game(Context context, AbstractDifficulty difficulty, boolean soundEnabled, Handler activityHandler,
                boolean isMultiplayer, boolean isHost, String roomCode) {
        super(context);
        this.difficulty = difficulty;
        this.audioManager = new GameAudioManager(context, soundEnabled);
        this.activityHandler = activityHandler;
        this.isMultiplayer = isMultiplayer;
        this.isHost = isHost;
        this.highFpsMode = edu.hitsz.settings.UserPreferences.isHighFpsEnabled(context);
        if (this.highFpsMode) {
            this.timeInterval = 8;
        }
        this.surfaceHolder = getHolder();
        this.surfaceHolder.addCallback(this);
        setFocusable(true);
        setFocusableInTouchMode(true);

        hudPaint.setColor(Color.RED);
        hudPaint.setStyle(Paint.Style.FILL);

        shieldPaint.setColor(Color.argb(200, 100, 180, 255));
        shieldPaint.setStyle(Paint.Style.FILL);

        comboPaint.setColor(Color.YELLOW);
        comboPaint.setStyle(Paint.Style.FILL);
        comboPaint.setTextAlign(Paint.Align.RIGHT);

        overlayPaint.setColor(Color.argb(170, 0, 0, 0));
        overlayTextPaint.setColor(Color.WHITE);
        overlayTextPaint.setTextAlign(Paint.Align.CENTER);

        particlePaint.setStyle(Paint.Style.FILL);

        bossBarBgPaint.setColor(Color.argb(150, 0, 0, 0));
        bossBarFgPaint.setColor(Color.RED);
        bossBarTextPaint.setColor(Color.WHITE);
        bossBarTextPaint.setTextAlign(Paint.Align.CENTER);

        enemyHpBgPaint.setColor(Color.argb(120, 60, 60, 60));
        enemyHpFgPaint.setColor(Color.GREEN);
        enemyHpTextPaint.setColor(Color.WHITE);
        enemyHpTextPaint.setTextAlign(Paint.Align.CENTER);
        enemyHpTextPaint.setTextSize(14);

        warningPaint.setColor(Color.argb(100, 255, 0, 0));
        warningPaint.setStyle(Paint.Style.FILL);

        flashPaint.setColor(Color.WHITE);
        flashPaint.setStyle(Paint.Style.FILL);

        setOnTouchListener((view, event) -> handleTouch(event));
    }

    @Override
    public void surfaceCreated(@NonNull SurfaceHolder holder) {
        initializeIfNeeded();
        syncAudioWithState();
        startLoop();
    }

    @Override
    public void surfaceChanged(@NonNull SurfaceHolder holder, int format, int width, int height) {
        Main.updateWindowSize(width, height);
        if (!initialized) {
            initializeIfNeeded();
        }
    }

    @Override
    public void surfaceDestroyed(@NonNull SurfaceHolder holder) {
        stopLoop();
        audioManager.pauseBackgroundMusic();
    }

    @Override
    public void run() {
        while (running) {
            long frameStart = System.currentTimeMillis();
            if (!gameOverFlag && !paused) {
                updateGame();
            }
            drawGame();
            long frameTime = System.currentTimeMillis() - frameStart;
            long sleepTime = Math.max(5, timeInterval - frameTime);
            try {
                Thread.sleep(sleepTime);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void startLoop() {
        if (gameThread != null && gameThread.isAlive()) {
            return;
        }
        running = true;
        gameThread = new Thread(this, "android-aircraft-war");
        gameThread.start();
    }

    private void stopLoop() {
        running = false;
        if (gameThread == null) {
            return;
        }
        try {
            gameThread.join(500);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
        gameThread = null;
    }

    private void initializeIfNeeded() {
        int width = getWidth() > 0 ? getWidth() : Main.BASE_WINDOW_WIDTH;
        int height = getHeight() > 0 ? getHeight() : Main.BASE_WINDOW_HEIGHT;
        Main.updateWindowSize(width, height);
        resetGameState();
        initialized = true;
    }

    private synchronized void resetGameState() {
        applyDifficultyForBackground(difficulty);
        ImageManager.init(getContext(), Main.WINDOW_WIDTH, Main.WINDOW_HEIGHT);
        HeroAircraft.resetInstance();
        heroAircraft = HeroAircraft.getInstance();
        heroAircraft.setLocation(
                Main.WINDOW_WIDTH / 2.0,
                Main.WINDOW_HEIGHT - Math.max(heroAircraft.getHeight(), 1)
        );
        heroAircraft.setBulletStrategy(new Directshoot());
        heroAircraft.setCurrentWeaponName("直射");
        heroAircraft.setBombCount(3);

        enemyAircrafts = new LinkedList<>();
        heroBullets = new LinkedList<>();
        enemyBullets = new LinkedList<>();
        props = new LinkedList<>();

        mobEnemyFactory = new MobEnemyFactory();
        eliteEnemyFactory = new EliteEnemyFactory();
        superEliteFactory = new SuperEliteFactory();
        bossEnemyFactory = new BossEnemyFactory();
        kamikazeFactory = new KamikazeFactory();
        sniperFactory = new SniperFactory();
        tankFactory = new TankFactory();
        bloodPropFactory = new BloodPropFactory();
        bombPropFactory = new BombPropFactory(this);
        bulletPropFactory = new BulletPropFactory();
        bulletPlusPropFactory = new BulletPlusPropFactory();
        shieldPropFactory = new ShieldPropFactory();
        scatterPropFactory = new ScatterPropFactory();
        laserPropFactory = new LaserPropFactory();

        score = 0;
        time = 0;
        backGroundTop = 0;
        bossAlive = false;
        bossScoreThreshold = 3000;
        enableDynamicDifficulty = false;
        difficultyIncreaseInterval = 10000;
        lastDifficultyIncreaseTime = 0;
        eliteProbabilityBonus = 0.0;
        enemyHpMultiplier = 1.0;
        enemyMaxNumber = 5;
        gameOverFlag = false;
        gameModeName = "简单";
        heroCycleDuration = 300;
        baseHeroCycleDuration = 300;
        heroCycleTime = 0;
        eliteCycleDuration = 1200;
        eliteCycleTime = 0;
        mobCycleDuration = 1200;
        mobCycleTime = 0;
        enemyGenerateCycleDuration = 1200;
        enemyGenerateCycleTime = 0;
        roundShotModeToken = 0;
        roundShotModeActive = false;

        stage = 1;
        bossKillCount = 0;
        screenShakeActive = false;
        paused = false;
        stageBgTint = 0;
        flashingObjects.clear();

        bombAbility = new BombAbility(this);

        applyDifficulty(difficulty);
        syncAudioWithState();
    }

    private boolean handleTouch(MotionEvent motionEvent) {
        if (gameOverFlag) {
            return true;
        }

        // Pause toggle: double tap with two fingers or long press area at top-left
        if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
            // Pause button: top-left corner area
            if (motionEvent.getX() < 80 && motionEvent.getY() < 80) {
                paused = !paused;
                return true;
            }

            // Exit button: bottom center area when paused
            if (paused) {
                int btnW = Main.WINDOW_WIDTH / 3;
                int btnH = 50;
                int btnX = (Main.WINDOW_WIDTH - btnW) / 2;
                int btnY = (int) (Main.WINDOW_HEIGHT / 2f + 100);
                if (motionEvent.getX() >= btnX && motionEvent.getX() <= btnX + btnW
                        && motionEvent.getY() >= btnY && motionEvent.getY() <= btnY + btnH) {
                    triggerImmediateExit();
                    return true;
                }
            }

            // Dodge: double tap detection
            long now = System.currentTimeMillis();
            if (now - lastTouchTime < 300) {
                if (dodgeAbility.canDodge(now) && !gameOverFlag) {
                    dodgeAbility.activate(now);
                    heroAircraft.setInvincible(true);
                }
                lastTouchTime = 0;
            } else {
                lastTouchTime = now;
            }
        }

        if (paused) {
            return true;
        }

        if (!initialized || heroAircraft == null) {
            return true;
        }
        if (motionEvent.getAction() != MotionEvent.ACTION_DOWN
                && motionEvent.getAction() != MotionEvent.ACTION_MOVE) {
            return true;
        }
        int halfWidth = Math.max(heroAircraft.getWidth() / 2, 1);
        int halfHeight = Math.max(heroAircraft.getHeight() / 2, 1);
        int x = clamp((int) motionEvent.getX(), halfWidth, Main.WINDOW_WIDTH - halfWidth);
        int y = clamp((int) motionEvent.getY(), halfHeight, Main.WINDOW_HEIGHT - halfHeight);
        heroAircraft.setLocation(x, y);
        return true;
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(value, max));
    }

    private synchronized void updateGame() {
        time += timeInterval;

        // Tick new systems
        comboManager.tick(System.currentTimeMillis());
        dodgeAbility.tick(System.currentTimeMillis());
        if (!dodgeAbility.isActive()) {
            heroAircraft.setInvincible(false);
        }
        heroAircraft.updateShieldRegen(System.currentTimeMillis(), timeInterval);
        explosionEffect.tick(timeInterval);

        // Update screen shake
        if (screenShakeActive) {
            screenShakeTime += timeInterval;
            if (screenShakeTime >= SCREEN_SHAKE_DURATION) {
                screenShakeActive = false;
                shakeOffsetX = 0;
                shakeOffsetY = 0;
            } else {
                shakeOffsetX = random.nextInt(8) - 4;
                shakeOffsetY = random.nextInt(8) - 4;
            }
        }

        // Flash timer
        if (flashTime > 0) {
            flashTime += timeInterval;
            if (flashTime >= FLASH_DURATION) {
                flashTime = 0;
                flashingObjects.clear();
            }
        }

        if (enableDynamicDifficulty && (time - lastDifficultyIncreaseTime) >= difficultyIncreaseInterval) {
            increaseDifficulty();
            lastDifficultyIncreaseTime = time;
        }

        if (heroCycleJudge()) {
            List<BaseBullet> bullets = heroAircraft.shoot();
            if (bullets != null) {
                heroBullets.addAll(bullets);
            }
        }

        if (eliteCycleJudge()) {
            for (AbstractAircraft enemy : enemyAircrafts) {
                if (enemy instanceof EliteEnemy || enemy instanceof SuperElite || enemy instanceof BossEnemy
                        || enemy instanceof SniperEnemy || enemy instanceof TankEnemy) {
                    List<BaseBullet> bullets = enemy.shoot();
                    if (bullets != null) {
                        enemyBullets.addAll(bullets);
                    }
                }
            }
        }

        if (enemyGenerateCycleJudge()) {
            generateEnemy();
        }

        // Update boss warning
        for (AbstractAircraft enemy : enemyAircrafts) {
            if (enemy instanceof BossEnemy) {
                ((BossEnemy) enemy).updateWarning(timeInterval);
            }
        }

        bulletsMoveAction();
        aircraftsMoveAction();
        propsMoveAction();
        crashCheckAction();
        postProcessAction();
        syncAudioWithState();
        heroAircraft.updateBulletEnhanceTime(timeInterval);

        // Update achievement tracking
        achievementManager.onScore(score);
        achievementManager.onStageReached(stage);

        if (heroAircraft.getHp() <= 0 && !gameOverFlag) {
            gameOverFlag = true;
            audioManager.handleGameOver();
            running = false;
            dispatchGameOver();
        }
    }

    private void dispatchGameOver() {
        if (activityHandler == null) {
            return;
        }
        Message message = Message.obtain();
        message.what = MSG_GAME_OVER;
        Bundle bundle = new Bundle();
        bundle.putInt(KEY_SCORE, score);
        bundle.putString(KEY_MODE, gameModeName);
        bundle.putString(KEY_TIME, LocalDateTime.now().format(GAME_OVER_TIME_FORMATTER));
        // Pass achievements
        List<Achievement> achievements = achievementManager.checkAchievements(System.currentTimeMillis());
        StringBuilder achievementNames = new StringBuilder();
        for (Achievement a : achievements) {
            achievementNames.append(a.getName()).append(";");
        }
        bundle.putString("achievements", achievementNames.toString());
        message.setData(bundle);
        activityHandler.sendMessage(message);
    }

    private void generateEnemy() {
        if (score >= bossScoreThreshold && !bossAlive) {
            AbstractEnemy bossEnemy = bossEnemyFactory.createEnemy(
                    Main.WINDOW_WIDTH / 2,
                    Math.max(100, ImageManager.BOSS_ENEMY_IMAGE.getHeight()),
                    0,
                    0
            );
            enemyAircrafts.add(bossEnemy);
            bossAlive = true;
            bossScoreThreshold += 2000;
            return;
        }

        if (bossAlive || enemyAircrafts.size() >= enemyMaxNumber) {
            return;
        }

        double mobProbability = Math.max(0.15, 0.5 - eliteProbabilityBonus);
        double eliteProbability = Math.min(0.4, 0.15 + eliteProbabilityBonus);
        double specialProbability = 0.1; // Kamikaze, Sniper, Tank share this
        double rand = random.nextDouble();
        AbstractEnemy newEnemy;
        if (rand < mobProbability) {
            newEnemy = mobEnemyFactory.createEnemy(
                    randomSpawnX(ImageManager.MOB_ENEMY_IMAGE),
                    randomSpawnY(),
                    0,
                    10
            );
        } else if (rand < mobProbability + eliteProbability) {
            newEnemy = eliteEnemyFactory.createEnemy(
                    randomSpawnX(ImageManager.ELITE_ENEMY_IMAGE),
                    randomSpawnY(),
                    0,
                    6
            );
        } else if (rand < mobProbability + eliteProbability + specialProbability) {
            // Random special enemy
            double specialRand = random.nextDouble();
            if (specialRand < 0.33) {
                newEnemy = kamikazeFactory.createEnemy(
                        randomSpawnX(ImageManager.KAMIKAZE_ENEMY_IMAGE),
                        randomSpawnY(),
                        2,
                        10
                );
            } else if (specialRand < 0.66) {
                newEnemy = sniperFactory.createEnemy(
                        randomSpawnX(ImageManager.SNIPER_ENEMY_IMAGE),
                        randomSpawnY(),
                        0,
                        4
                );
            } else {
                newEnemy = tankFactory.createEnemy(
                        randomSpawnX(ImageManager.TANK_ENEMY_IMAGE),
                        randomSpawnY(),
                        0,
                        5
                );
            }
        } else if (random.nextDouble() < 0.3) {
            newEnemy = superEliteFactory.createEnemy(
                    randomSpawnX(ImageManager.SUPER_ELITE_ENEMY_IMAGE),
                    randomSpawnY(),
                    0,
                    6
            );
        } else {
            newEnemy = mobEnemyFactory.createEnemy(
                    randomSpawnX(ImageManager.MOB_ENEMY_IMAGE),
                    randomSpawnY(),
                    0,
                    10
            );
        }
        enemyAircrafts.add(newEnemy);
    }

    private int randomSpawnX(Bitmap bitmap) {
        int halfWidth = Math.max(bitmap.getWidth() / 2, 1);
        int available = Math.max(1, Main.WINDOW_WIDTH - halfWidth * 2);
        return halfWidth + random.nextInt(available);
    }

    private int randomSpawnY() {
        return random.nextInt(Math.max(1, (int) (Main.WINDOW_HEIGHT * 0.05) + 1));
    }

    private boolean heroCycleJudge() {
        heroCycleTime += timeInterval;
        if (heroCycleTime >= heroCycleDuration) {
            heroCycleTime %= heroCycleDuration;
            return true;
        }
        return false;
    }

    private boolean eliteCycleJudge() {
        eliteCycleTime += timeInterval;
        if (eliteCycleTime >= eliteCycleDuration) {
            eliteCycleTime %= eliteCycleDuration;
            return true;
        }
        return false;
    }

    private boolean mobCycleJudge() {
        mobCycleTime += timeInterval;
        if (mobCycleTime >= mobCycleDuration) {
            mobCycleTime %= mobCycleDuration;
            return true;
        }
        return false;
    }

    private boolean enemyGenerateCycleJudge() {
        enemyGenerateCycleTime += timeInterval;
        if (enemyGenerateCycleTime >= enemyGenerateCycleDuration) {
            enemyGenerateCycleTime %= enemyGenerateCycleDuration;
            return true;
        }
        return false;
    }

    private void bulletsMoveAction() {
        for (BaseBullet bullet : heroBullets) {
            bullet.forward();
        }
        for (BaseBullet bullet : enemyBullets) {
            bullet.forward();
        }
    }

    private void aircraftsMoveAction() {
        for (AbstractAircraft enemyAircraft : enemyAircrafts) {
            enemyAircraft.forward();
        }
    }

    private void propsMoveAction() {
        for (BaseProp prop : props) {
            prop.forward();
        }
    }

    private void crashCheckAction() {
        for (BaseBullet bullet : enemyBullets) {
            if (bullet.notValid()) {
                continue;
            }
            if (heroAircraft.crash(bullet)) {
                heroAircraft.decreaseHp(bullet.getPower());
                addFlash(heroAircraft);
                comboManager.onHit();
                bullet.vanish();
            }
        }

        for (BaseBullet bullet : heroBullets) {
            if (bullet.notValid()) {
                continue;
            }
            for (AbstractAircraft enemyAircraft : enemyAircrafts) {
                if (enemyAircraft.notValid()) {
                    continue;
                }
                if (enemyAircraft.crash(bullet)) {
                    audioManager.playBulletHitEffect();
                    enemyAircraft.decreaseHp(bullet.getPower());
                    addFlash(enemyAircraft);
                    bullet.vanish();
                }
            }
        }

        // Check enemy deaths
        for (AbstractAircraft enemyAircraft : enemyAircrafts) {
            if (enemyAircraft.getHp() > 0) {
                continue;
            }
            // Combo and scoring
            long currentTime = System.currentTimeMillis();
            comboManager.onEnemyKilled(currentTime);
            int baseScore = enemyAircraft.getScore();
            int bonusScore = (int) (baseScore * comboManager.getMultiplier());
            score += bonusScore;

            // Achievement tracking
            achievementManager.onEnemyKilled();
            achievementManager.onCombo(comboManager.getComboCount());

            // Spawn particles
            explosionEffect.spawn(enemyAircraft.getLocationX(), enemyAircraft.getLocationY());

            enemyAircraft.vanish();
            if (enemyAircraft instanceof SuperElite) {
                if (random.nextDouble() < 0.8) {
                    generateProp(enemyAircraft.getLocationX(), enemyAircraft.getLocationY());
                }
            } else if (enemyAircraft instanceof BossEnemy) {
                bossAlive = false;
                bossKillCount++;
                stage++;
                stageBgTint = (stageBgTint + 30) % 360;
                achievementManager.onBossKilled();
                triggerScreenShake();
                int propCount = random.nextInt(3) + 1;
                for (int i = 0; i < propCount; i++) {
                    int offsetX = random.nextInt(100) - 50;
                    int offsetY = random.nextInt(100) - 50;
                    generateProp(enemyAircraft.getLocationX() + offsetX, enemyAircraft.getLocationY() + offsetY);
                }
                // Give bomb reward
                heroAircraft.addBomb(1);
            } else if (enemyAircraft instanceof EliteEnemy) {
                if (random.nextDouble() < 0.5) {
                    generateProp(enemyAircraft.getLocationX(), enemyAircraft.getLocationY());
                }
            } else if (enemyAircraft instanceof TankEnemy) {
                if (random.nextDouble() < 0.7) {
                    generateProp(enemyAircraft.getLocationX(), enemyAircraft.getLocationY());
                }
            } else if (enemyAircraft instanceof KamikazeEnemy) {
                // Kamikaze drops props less often
                if (random.nextDouble() < 0.3) {
                    generateProp(enemyAircraft.getLocationX(), enemyAircraft.getLocationY());
                }
            }
        }

        // Collision: hero vs enemy
        for (AbstractAircraft enemyAircraft : enemyAircrafts) {
            if (enemyAircraft.notValid()) {
                continue;
            }
            if (enemyAircraft.crash(heroAircraft) || heroAircraft.crash(enemyAircraft)) {
                enemyAircraft.vanish();
                heroAircraft.decreaseHp(Integer.MAX_VALUE);
                comboManager.onHit();
            }
        }

        // Prop pickup
        for (BaseProp prop : props) {
            if (prop.notValid()) {
                continue;
            }
            if (heroAircraft.crash(prop) || prop.crash(heroAircraft)) {
                for (AbstractAircraft enemyAircraft : enemyAircrafts) {
                    prop.registerObserver(enemyAircraft);
                }
                for (BaseBullet bullet : enemyBullets) {
                    prop.registerObserver(bullet);
                }
                prop.effect(this, heroAircraft);
                prop.vanish();
            }
        }
    }

    private void generateProp(int x, int y) {
        int propType = random.nextInt(7);
        BaseProp prop;
        int speedX = random.nextInt(5) - 2;
        int speedY = 5;
        switch (propType) {
            case 0:
                prop = bloodPropFactory.createProp(x, y, speedX, speedY);
                break;
            case 1:
                prop = bombPropFactory.createProp(x, y, speedX, speedY);
                break;
            case 2:
                prop = bulletPropFactory.createProp(x, y, speedX, speedY);
                break;
            case 3:
                prop = shieldPropFactory.createProp(x, y, speedX, speedY);
                break;
            case 4:
                prop = scatterPropFactory.createProp(x, y, speedX, speedY);
                break;
            case 5:
                prop = laserPropFactory.createProp(x, y, speedX, speedY);
                break;
            case 6:
            default:
                prop = bulletPlusPropFactory.createProp(x, y, speedX, speedY);
                break;
        }
        props.add(prop);
    }

    private void postProcessAction() {
        enemyBullets.removeIf(AbstractFlyingObject::notValid);
        heroBullets.removeIf(AbstractFlyingObject::notValid);
        enemyAircrafts.removeIf(AbstractFlyingObject::notValid);
        props.removeIf(AbstractFlyingObject::notValid);
        bossAlive = false;
        for (AbstractAircraft enemyAircraft : enemyAircrafts) {
            if (enemyAircraft instanceof BossEnemy) {
                bossAlive = true;
                break;
            }
        }
    }

    private void drawGame() {
        if (!surfaceHolder.getSurface().isValid()) {
            return;
        }
        Canvas canvas = surfaceHolder.lockCanvas();
        if (canvas == null) {
            return;
        }
        try {
            render(canvas);
        } finally {
            surfaceHolder.unlockCanvasAndPost(canvas);
        }
    }

    private void render(Canvas canvas) {
        // Apply screen shake offset
        canvas.save();
        if (screenShakeActive) {
            canvas.translate(shakeOffsetX, shakeOffsetY);
        }

        drawBackground(canvas);
        paintImageWithPositionRevised(canvas, enemyBullets);
        paintImageWithPositionRevised(canvas, heroBullets);
        paintImageWithPositionRevised(canvas, enemyAircrafts);
        drawEnemyHpBars(canvas);
        paintImageWithPositionRevised(canvas, props);

        // Draw flashing objects
        drawFlashingObjects(canvas);

        // Draw particles
        drawParticles(canvas);

        // Draw boss warning
        drawBossWarnings(canvas);

        // Draw hero
        if (heroAircraft != null && ImageManager.HERO_IMAGE != null) {
            float alpha = dodgeAbility.isActive() ? 0.5f : 1.0f;
            canvas.saveLayerAlpha(0, 0, Main.WINDOW_WIDTH, Main.WINDOW_HEIGHT, (int) (alpha * 255));
            canvas.drawBitmap(
                    ImageManager.HERO_IMAGE,
                    heroAircraft.getLocationX() - ImageManager.HERO_IMAGE.getWidth() / 2f,
                    heroAircraft.getLocationY() - ImageManager.HERO_IMAGE.getHeight() / 2f,
                    null
            );
            canvas.restore();
        }

        canvas.restore();

        paintHud(canvas);
        if (bossAlive) {
            paintBossBar(canvas);
        }
        if (gameOverFlag) {
            paintGameOver(canvas);
        }
        if (paused) {
            paintPauseOverlay(canvas);
        }
        // Pause button hint
        paintPauseButton(canvas);
    }

    private void drawBackground(Canvas canvas) {
        Bitmap background = ImageManager.BACKGROUND_IMAGE;
        if (background == null) {
            canvas.drawColor(Color.BLACK);
            return;
        }
        canvas.drawBitmap(background, 0, backGroundTop - Main.WINDOW_HEIGHT, null);
        canvas.drawBitmap(background, 0, backGroundTop, null);
        backGroundTop += 2;
        if (backGroundTop >= Main.WINDOW_HEIGHT) {
            backGroundTop = 0;
        }
        // Stage tint overlay
        if (stageBgTint > 0) {
            Paint tintPaint = new Paint();
            tintPaint.setColor(Color.argb(30,
                    (stageBgTint * 2) % 256,
                    (stageBgTint * 3) % 256,
                    (stageBgTint * 5) % 256));
            canvas.drawRect(0, 0, Main.WINDOW_WIDTH, Main.WINDOW_HEIGHT, tintPaint);
        }
    }

    private void paintImageWithPositionRevised(Canvas canvas, List<? extends AbstractFlyingObject> objects) {
        for (AbstractFlyingObject object : objects) {
            Bitmap image = object.getImage();
            if (image == null) {
                continue;
            }
            canvas.drawBitmap(
                    image,
                    object.getLocationX() - image.getWidth() / 2f,
                    object.getLocationY() - image.getHeight() / 2f,
                    null
            );
        }
    }

    private void drawFlashingObjects(Canvas canvas) {
        if (flashTime <= 0 || flashTime >= FLASH_DURATION) return;
        for (AbstractFlyingObject obj : flashingObjects) {
            Bitmap image = obj.getImage();
            if (image == null) continue;
            canvas.drawBitmap(
                    image,
                    obj.getLocationX() - image.getWidth() / 2f,
                    obj.getLocationY() - image.getHeight() / 2f,
                    flashPaint
            );
        }
    }

    private void drawParticles(Canvas canvas) {
        for (Particle p : explosionEffect.getParticles()) {
            particlePaint.setColor(p.getColor());
            canvas.drawCircle(p.getX(), p.getY(), p.getSize(), particlePaint);
        }
    }

    private void drawBossWarnings(Canvas canvas) {
        for (AbstractAircraft enemy : enemyAircrafts) {
            if (enemy instanceof BossEnemy) {
                BossEnemy boss = (BossEnemy) enemy;
                if (boss.isWarningActive()) {
                    int wx = boss.getWarningX();
                    int radius = 60;
                    canvas.drawCircle(wx, Main.WINDOW_HEIGHT * 0.3f, radius, warningPaint);
                }
            }
        }
    }

    private void drawEnemyHpBars(Canvas canvas) {
        float barWidth = Math.max(40f, Main.WINDOW_WIDTH * 0.08f);
        float barHeight = Math.max(5f, Main.WINDOW_WIDTH * 0.008f);
        float barYOffset = -(barHeight + 8);

        for (AbstractAircraft enemy : enemyAircrafts) {
            if (enemy instanceof BossEnemy) continue;
            if (enemy.notValid()) continue;

            Bitmap image = enemy.getImage();
            if (image == null) continue;

            int currentHp = enemy.getHp();
            int maxHp = enemy.getMaxHp() != 0 ? enemy.getMaxHp() : currentHp;
            if (maxHp <= 0) continue;

            float hpRatio = Math.max(0, Math.min(1, (float) currentHp / maxHp));

            float cx = enemy.getLocationX();
            float cy = enemy.getLocationY() - image.getHeight() / 2f + barYOffset;

            // Background
            canvas.drawRect(
                    cx - barWidth / 2f, cy,
                    cx + barWidth / 2f, cy + barHeight,
                    enemyHpBgPaint
            );

            // Foreground
            if (hpRatio > 0.5f) {
                enemyHpFgPaint.setColor(Color.GREEN);
            } else if (hpRatio > 0.25f) {
                enemyHpFgPaint.setColor(Color.YELLOW);
            } else {
                enemyHpFgPaint.setColor(Color.RED);
            }
            canvas.drawRect(
                    cx - barWidth / 2f, cy,
                    cx - barWidth / 2f + barWidth * hpRatio, cy + barHeight,
                    enemyHpFgPaint
            );
        }
    }

    private void paintHud(Canvas canvas) {
        float textSize = Math.max(28f, Main.WINDOW_WIDTH / 20f);
        hudPaint.setTextSize(textSize);
        float lineHeight = textSize * 1.15f;
        float rightX = Main.WINDOW_WIDTH - 24;
        float y = 40f;

        // 得分（居中）
        canvas.drawText("得分: " + score, Main.WINDOW_WIDTH / 2f, y, hudPaint);

        // 关卡
        canvas.drawText("关卡: " + stage, Main.WINDOW_WIDTH / 2f, y + lineHeight, hudPaint);

        // 血条（左侧）
        float barWidth = Main.WINDOW_WIDTH * 0.35f;
        float barHeight = Math.max(22f, Main.WINDOW_WIDTH * 0.045f);
        float barGap = Math.max(6f, Main.WINDOW_WIDTH * 0.008f);
        float barX = 16;
        float hpBarY = y + lineHeight + barHeight + barGap;
        Paint bgPaint = new Paint();
        bgPaint.setColor(Color.argb(180, 30, 30, 30));

        // 血条标签
        Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelPaint.setColor(Color.argb(200, 255, 255, 255));
        labelPaint.setTextSize(Math.max(14f, Main.WINDOW_WIDTH * 0.028f));

        canvas.drawText("HP", barX, hpBarY - 4, labelPaint);

        canvas.drawRoundRect(barX, hpBarY, barX + barWidth, hpBarY + barHeight, 4, 4, bgPaint);
        float hpRatio = Math.max(0, (float) heroAircraft.getHp() / heroAircraft.getMaxHp());
        Paint hpPaint = new Paint();
        hpPaint.setColor(hpRatio > 0.3f ? Color.argb(255, 76, 175, 80) : Color.argb(255, 244, 67, 54));
        canvas.drawRoundRect(barX, hpBarY, barX + barWidth * hpRatio, hpBarY + barHeight, 4, 4, hpPaint);

        // 血条数值（居中，带阴影）
        Paint hpTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        hpTextPaint.setColor(Color.WHITE);
        hpTextPaint.setTextSize(Math.max(16f, barHeight * 0.6f));
        hpTextPaint.setTextAlign(Paint.Align.CENTER);
        hpTextPaint.setFakeBoldText(true);
        canvas.drawText(heroAircraft.getHp() + " / " + heroAircraft.getMaxHp(),
                barX + barWidth / 2f, hpBarY + barHeight * 0.68f, hpTextPaint);
        hpTextPaint.setTextAlign(Paint.Align.LEFT);

        // 蓝条（血条下方，有间距）
        float shieldBarY = hpBarY + barHeight + barGap + barHeight * 0.4f;

        canvas.drawText("Shield", barX, shieldBarY - 4, labelPaint);

        canvas.drawRoundRect(barX, shieldBarY, barX + barWidth, shieldBarY + barHeight, 4, 4, bgPaint);
        float shieldRatio = (float) heroAircraft.getShield() / heroAircraft.getMaxShield();
        Paint shieldFillPaint = new Paint();
        shieldFillPaint.setColor(Color.argb(255, 33, 150, 243));
        canvas.drawRoundRect(barX, shieldBarY, barX + barWidth * shieldRatio, shieldBarY + barHeight, 4, 4, shieldFillPaint);

        // 蓝条数值
        Paint shieldTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        shieldTextPaint.setColor(Color.WHITE);
        shieldTextPaint.setTextSize(Math.max(16f, barHeight * 0.6f));
        shieldTextPaint.setTextAlign(Paint.Align.CENTER);
        shieldTextPaint.setFakeBoldText(true);
        canvas.drawText(heroAircraft.getShield() + " / " + heroAircraft.getMaxShield(),
                barX + barWidth / 2f, shieldBarY + barHeight * 0.68f, shieldTextPaint);
        shieldTextPaint.setTextAlign(Paint.Align.LEFT);

        // 连击（右侧）
        int combo = comboManager.getComboCount();
        if (combo > 0) {
            comboPaint.setTextSize(textSize);
            String comboText = combo + "连击 (x" + String.format("%.1f", comboManager.getMultiplier()) + ")";
            canvas.drawText(comboText, rightX, y + lineHeight, comboPaint);
        }

        // 武器、炸弹、闪避冷却
        float infoY = shieldBarY + barHeight + 20;
        hudPaint.setTextSize(Math.max(22f, Main.WINDOW_WIDTH / 26f));
        float smallLine = hudPaint.getTextSize() * 1.1f;

        canvas.drawText("武器: " + heroAircraft.getCurrentWeaponName(), 16, infoY, hudPaint);
        canvas.drawText("炸弹: " + heroAircraft.getBombCount(), 16, infoY + smallLine, hudPaint);

        // 闪避冷却
        float dodgeProgress = dodgeAbility.getCooldownProgress(System.currentTimeMillis());
        String dodgeText = dodgeAbility.isActive() ? "闪避中!" :
                dodgeProgress >= 1.0f ? "闪避: 就绪" :
                        String.format("闪避: %.0f秒", (1.0f - dodgeProgress) * dodgeAbility.getCooldownMs() / 1000);
        canvas.drawText(dodgeText, 16, infoY + smallLine * 2, hudPaint);
    }

    private void paintBossBar(Canvas canvas) {
        for (AbstractAircraft enemy : enemyAircrafts) {
            if (enemy instanceof BossEnemy) {
                BossEnemy boss = (BossEnemy) enemy;
                float barWidth = Main.WINDOW_WIDTH * 0.8f;
                float barHeight = 16;
                float barX = (Main.WINDOW_WIDTH - barWidth) / 2;
                float barY = 10;

                canvas.drawRect(barX, barY, barX + barWidth, barY + barHeight, bossBarBgPaint);

                float bossHpRatio = Math.max(0, (float) boss.getHp() / boss.getMaxHp());
                Paint phasePaint = new Paint();
                if (boss.getCurrentPhase() == BossEnemy.Phase.PHASE_3) {
                    phasePaint.setColor(Color.MAGENTA);
                } else if (boss.getCurrentPhase() == BossEnemy.Phase.PHASE_2) {
                    phasePaint.setColor(Color.YELLOW);
                } else {
                    phasePaint.setColor(Color.RED);
                }
                canvas.drawRect(barX, barY, barX + barWidth * bossHpRatio, barY + barHeight, phasePaint);

                bossBarTextPaint.setTextSize(Math.max(18f, Main.WINDOW_WIDTH / 30f));
                String phaseName = boss.getCurrentPhase().name().replace("PHASE_", "阶段");
                canvas.drawText("BOSS - " + phaseName, Main.WINDOW_WIDTH / 2f, barY + barHeight + 20, bossBarTextPaint);
                break;
            }
        }
    }

    private void paintGameOver(Canvas canvas) {
        canvas.drawRect(0, 0, Main.WINDOW_WIDTH, Main.WINDOW_HEIGHT, overlayPaint);
        overlayTextPaint.setTextSize(Math.max(48f, Main.WINDOW_WIDTH / 12f));
        float centerX = Main.WINDOW_WIDTH / 2f;
        float centerY = Main.WINDOW_HEIGHT / 2f - 40;
        canvas.drawText("游戏结束", centerX, centerY, overlayTextPaint);

        overlayTextPaint.setTextSize(Math.max(28f, Main.WINDOW_WIDTH / 20f));
        canvas.drawText("得分: " + score, centerX, centerY + 50, overlayTextPaint);
        canvas.drawText("关卡: " + stage, centerX, centerY + 90, overlayTextPaint);

        // Show achievements
        List<Achievement> achievements = achievementManager.getUnlockedThisSession();
        if (!achievements.isEmpty()) {
            overlayTextPaint.setTextSize(Math.max(22f, Main.WINDOW_WIDTH / 24f));
            canvas.drawText("获得成就:", centerX, centerY + 140, overlayTextPaint);
            for (int i = 0; i < achievements.size(); i++) {
                canvas.drawText(achievements.get(i).getName(), centerX, centerY + 175 + i * 30, overlayTextPaint);
            }
        }

        overlayTextPaint.setTextSize(Math.max(24f, Main.WINDOW_WIDTH / 22f));
        canvas.drawText("正在打开排行榜...", centerX, centerY + 240, overlayTextPaint);
    }

    private void paintPauseOverlay(Canvas canvas) {
        canvas.drawRect(0, 0, Main.WINDOW_WIDTH, Main.WINDOW_HEIGHT, overlayPaint);
        overlayTextPaint.setTextSize(Math.max(56f, Main.WINDOW_WIDTH / 10f));
        canvas.drawText("已暂停", Main.WINDOW_WIDTH / 2f, Main.WINDOW_HEIGHT / 2f, overlayTextPaint);
        overlayTextPaint.setTextSize(Math.max(28f, Main.WINDOW_WIDTH / 18f));
        canvas.drawText("点击左上角继续", Main.WINDOW_WIDTH / 2f, Main.WINDOW_HEIGHT / 2f + 60, overlayTextPaint);

        // 立即退出按钮
        int btnW = Main.WINDOW_WIDTH / 3;
        int btnH = 50;
        int btnX = (Main.WINDOW_WIDTH - btnW) / 2;
        int btnY = (int) (Main.WINDOW_HEIGHT / 2f + 100);
        Paint exitBtnPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        exitBtnPaint.setColor(Color.argb(200, 220, 53, 69));
        exitBtnPaint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(btnX, btnY, btnX + btnW, btnY + btnH, 8, 8, exitBtnPaint);

        Paint exitTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        exitTextPaint.setColor(Color.WHITE);
        exitTextPaint.setTextSize(Math.max(22f, Main.WINDOW_WIDTH / 24f));
        exitTextPaint.setTextAlign(Paint.Align.CENTER);
        exitTextPaint.setFakeBoldText(true);
        canvas.drawText("立即退出", Main.WINDOW_WIDTH / 2f, btnY + btnH * 0.6f, exitTextPaint);
        exitTextPaint.setTextAlign(Paint.Align.LEFT);
    }

    private void paintPauseButton(Canvas canvas) {
        if (gameOverFlag || paused) return;
        Paint btnPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        btnPaint.setColor(Color.argb(120, 255, 255, 255));
        btnPaint.setStyle(Paint.Style.FILL);
        int btnSize = 40;
        canvas.drawRoundRect(10, 10, 10 + btnSize, 10 + btnSize, 8, 8, btnPaint);
        Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        iconPaint.setColor(Color.BLACK);
        canvas.drawRect(18, 18, 24, 32, iconPaint);
        canvas.drawRect(28, 18, 34, 32, iconPaint);
    }

    private void syncAudioWithState() {
        if (gameOverFlag) {
            audioManager.pauseBackgroundMusic();
            return;
        }
        if (bossAlive) {
            audioManager.playBossBgm();
            return;
        }
        audioManager.playNormalBgm();
    }

    public void onHostPause() {
        audioManager.pauseBackgroundMusic();
    }

    public void onHostResume() {
        syncAudioWithState();
    }

    public void releaseResources() {
        stopLoop();
        audioManager.release();
    }

    public void playSupplyEffect() {
        audioManager.playSupplyEffect();
    }

    public void playBombEffect() {
        audioManager.playBombEffect();
    }

    public void triggerBombEffect() {
        audioManager.playBombEffect();
        // Clear all enemy bullets
        enemyBullets.clear();
        // Damage all enemies
        for (AbstractAircraft enemy : enemyAircrafts) {
            enemy.decreaseHp(200);
            addFlash(enemy);
        }
        triggerScreenShake();
        // Spawn big explosion at screen center
        explosionEffect.spawn(Main.WINDOW_WIDTH / 2f, Main.WINDOW_HEIGHT / 3f);
        explosionEffect.spawn(Main.WINDOW_WIDTH / 3f, Main.WINDOW_HEIGHT / 2f);
        explosionEffect.spawn(Main.WINDOW_WIDTH * 2f / 3f, Main.WINDOW_HEIGHT / 2f);
    }

    public void applyDifficulty(AbstractDifficulty difficulty) {
        if (difficulty == null) {
            return;
        }
        difficulty.apply(this);
        gameModeName = difficulty.getDifficultyName();
    }

    private void applyDifficultyForBackground(AbstractDifficulty difficulty) {
        if (difficulty instanceof edu.hitsz.difficulty_setting.HardDifficulty) {
            ImageManager.setBackgroundRes(R.drawable.bg5);
        } else if (difficulty instanceof edu.hitsz.difficulty_setting.NormalDifficulty) {
            ImageManager.setBackgroundRes(R.drawable.bg3);
        } else {
            ImageManager.setBackgroundRes(R.drawable.bg);
        }
    }

    public void setEnemyMaxNumber(int enemyMaxNumber) {
        this.enemyMaxNumber = enemyMaxNumber;
    }

    public void setHeroCycleDuration(int heroCycleDuration) {
        baseHeroCycleDuration = heroCycleDuration;
        if (!roundShotModeActive) {
            this.heroCycleDuration = heroCycleDuration;
        }
    }

    public int getHeroCycleDuration() {
        return heroCycleDuration;
    }

    public synchronized int activateRoundShotMode() {
        roundShotModeActive = true;
        roundShotModeToken++;
        heroCycleDuration = Math.max(baseHeroCycleDuration, ROUND_SHOT_HERO_CYCLE_DURATION);
        return roundShotModeToken;
    }

    public synchronized boolean isRoundShotModeActive() {
        return roundShotModeActive;
    }

    public synchronized boolean deactivateRoundShotMode(int token) {
        if (!roundShotModeActive || token != roundShotModeToken) {
            return false;
        }
        roundShotModeActive = false;
        heroCycleDuration = baseHeroCycleDuration;
        return true;
    }

    public void setEliteCycleDuration(int eliteCycleDuration) {
        this.eliteCycleDuration = eliteCycleDuration;
    }

    public void setMobCycleDuration(int mobCycleDuration) {
        this.mobCycleDuration = mobCycleDuration;
    }

    public void setEnemyGenerateCycleDuration(int enemyGenerateCycleDuration) {
        this.enemyGenerateCycleDuration = enemyGenerateCycleDuration;
    }

    public void setBossScoreThreshold(int bossScoreThreshold) {
        this.bossScoreThreshold = bossScoreThreshold;
    }

    public void setEliteHp(int eliteHp) {
        EliteEnemyFactory.setHp(eliteHp);
    }

    public void setHeroHp(int heroHp) {
        heroAircraft.setHp(heroHp);
    }

    public void setHeropower(int power) {
        heroAircraft.setPower(power);
    }

    public void enableDynamicDifficulty(boolean enable) {
        this.enableDynamicDifficulty = enable;
    }

    public void setDifficultyIncreaseInterval(int interval) {
        this.difficultyIncreaseInterval = interval;
    }

    private void increaseDifficulty() {
        eliteProbabilityBonus += 0.05;
        enemyHpMultiplier += 0.02;
        ((MobEnemyFactory) mobEnemyFactory).setHp((int) (INITIAL_MOB_HP * enemyHpMultiplier));
        ((EliteEnemyFactory) eliteEnemyFactory).setHp((int) (INITIAL_ELITE_HP * enemyHpMultiplier));
        ((SuperEliteFactory) superEliteFactory).setHp((int) (INITIAL_SUPER_ELITE_HP * enemyHpMultiplier));
        enemyGenerateCycleDuration = Math.max(500, (int) (enemyGenerateCycleDuration * 0.95));
        eliteCycleDuration = Math.max(600, (int) (eliteCycleDuration * 0.95));
        mobCycleDuration = Math.max(600, (int) (mobCycleDuration * 0.95));
    }

    private void addFlash(AbstractFlyingObject obj) {
        flashingObjects.clear();
        flashingObjects.add(obj);
        flashTime = 0;
    }

    private void triggerScreenShake() {
        screenShakeActive = true;
        screenShakeTime = 0;
    }

    public void triggerImmediateExit() {
        running = false;
        gameOverFlag = true;
        if (activityHandler != null) {
            Message message = Message.obtain();
            message.what = MSG_IMMEDIATE_EXIT;
            Bundle bundle = new Bundle();
            bundle.putInt(KEY_SCORE, score);
            bundle.putString(KEY_MODE, gameModeName);
            bundle.putString(KEY_TIME, java.time.LocalDateTime.now().format(GAME_OVER_TIME_FORMATTER));
            message.setData(bundle);
            activityHandler.sendMessage(message);
        }
    }

    public boolean isPaused() {
        return paused;
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
    }

    public List<Achievement> getUnlockedAchievements() {
        return achievementManager.getUnlockedThisSession();
    }
}
