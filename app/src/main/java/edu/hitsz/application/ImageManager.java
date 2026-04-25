package edu.hitsz.application;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;

import java.util.HashMap;
import java.util.Map;

import edu.hitsz.R;
import edu.hitsz.aircraft.BossEnemy;
import edu.hitsz.aircraft.EliteEnemy;
import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.aircraft.KamikazeEnemy;
import edu.hitsz.aircraft.MobEnemy;
import edu.hitsz.aircraft.SniperEnemy;
import edu.hitsz.aircraft.SuperElite;
import edu.hitsz.aircraft.TankEnemy;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.bullet.HeroBullet;
import edu.hitsz.prop.BloodProp;
import edu.hitsz.prop.BombProp;
import edu.hitsz.prop.BulletPlusProp;
import edu.hitsz.prop.BulletProp;
import edu.hitsz.prop.LaserProp;
import edu.hitsz.prop.ScatterProp;
import edu.hitsz.prop.ShieldProp;

public final class ImageManager {
    private static final float AIRCRAFT_SCALE_FACTOR = 0.52f;
    private static final float BOSS_SCALE_FACTOR = 0.58f;
    private static final float BULLET_SCALE_FACTOR = 0.5f;
    private static final float PROP_SCALE_FACTOR = 0.78f;

    private static final Map<String, Bitmap> CLASSNAME_IMAGE_MAP = new HashMap<>();

    public static Bitmap BACKGROUND_IMAGE;

    private static int currentBackgroundRes = R.drawable.bg;
    public static Bitmap HERO_IMAGE;
    public static Bitmap HERO_P2_IMAGE;
    public static Bitmap ELITE_ENEMY_IMAGE;
    public static Bitmap HERO_BULLET_IMAGE;
    public static Bitmap ENEMY_BULLET_IMAGE;
    public static Bitmap MOB_ENEMY_IMAGE;
    public static Bitmap SUPER_ELITE_ENEMY_IMAGE;
    public static Bitmap BOSS_ENEMY_IMAGE;
    public static Bitmap BLOOD_PROP_IMAGE;
    public static Bitmap BOMB_PROP_IMAGE;
    public static Bitmap BULLET_PROP_IMAGE;
    public static Bitmap BULLET_PLUS_PROP_IMAGE;
    public static Bitmap KAMIKAZE_ENEMY_IMAGE;
    public static Bitmap SNIPER_ENEMY_IMAGE;
    public static Bitmap TANK_ENEMY_IMAGE;
    public static Bitmap SHIELD_PROP_IMAGE;
    public static Bitmap LASER_PROP_IMAGE;
    public static Bitmap SCATTER_PROP_IMAGE;

    private ImageManager() {
    }

    public static void setBackgroundRes(int resId) {
        currentBackgroundRes = resId;
    }

    public static void init(Context context, int screenWidth, int screenHeight) {
        float scale = Math.min(
                screenWidth / (float) Main.BASE_WINDOW_WIDTH,
                screenHeight / (float) Main.BASE_WINDOW_HEIGHT
        );
        float aircraftScale = scale * AIRCRAFT_SCALE_FACTOR;
        float bossScale = scale * BOSS_SCALE_FACTOR;
        float propScale = scale * PROP_SCALE_FACTOR;
        CLASSNAME_IMAGE_MAP.clear();

        BACKGROUND_IMAGE = scaleBitmap(context, currentBackgroundRes, screenWidth, screenHeight);
        HERO_IMAGE = scaleBitmap(context, R.drawable.hero, aircraftScale);
        HERO_P2_IMAGE = tintBitmap(HERO_IMAGE, 1.0f, 0.3f, 0.3f); // Red tint for P2
        ELITE_ENEMY_IMAGE = scaleBitmap(context, R.drawable.elite, aircraftScale);
        MOB_ENEMY_IMAGE = scaleBitmap(context, R.drawable.mob, aircraftScale);
        SUPER_ELITE_ENEMY_IMAGE = scaleBitmap(context, R.drawable.elite_plus, aircraftScale);
        BOSS_ENEMY_IMAGE = scaleBitmap(context, R.drawable.boss, bossScale);
        float bulletScale = scale * BULLET_SCALE_FACTOR;
        HERO_BULLET_IMAGE = scaleBitmap(context, R.drawable.bullet_hero, bulletScale);
        ENEMY_BULLET_IMAGE = scaleBitmap(context, R.drawable.bullet_enemy, bulletScale);
        BLOOD_PROP_IMAGE = scaleBitmap(context, R.drawable.prop_blood, propScale);
        BOMB_PROP_IMAGE = scaleBitmap(context, R.drawable.prop_bomb, propScale);
        BULLET_PROP_IMAGE = scaleBitmap(context, R.drawable.prop_bullet, propScale);
        BULLET_PLUS_PROP_IMAGE = scaleBitmap(context, R.drawable.prop_bullet_plus, propScale);

        // Reuse existing images for new types (no new image assets needed)
        KAMIKAZE_ENEMY_IMAGE = MOB_ENEMY_IMAGE;
        SNIPER_ENEMY_IMAGE = ELITE_ENEMY_IMAGE;
        TANK_ENEMY_IMAGE = scaleBitmap(context, R.drawable.elite_plus, aircraftScale * 1.2f);
        SHIELD_PROP_IMAGE = BLOOD_PROP_IMAGE;
        LASER_PROP_IMAGE = BULLET_PROP_IMAGE;
        SCATTER_PROP_IMAGE = BULLET_PLUS_PROP_IMAGE;

        CLASSNAME_IMAGE_MAP.put(HeroAircraft.class.getName(), HERO_IMAGE);
        CLASSNAME_IMAGE_MAP.put(MobEnemy.class.getName(), MOB_ENEMY_IMAGE);
        CLASSNAME_IMAGE_MAP.put(EliteEnemy.class.getName(), ELITE_ENEMY_IMAGE);
        CLASSNAME_IMAGE_MAP.put(SuperElite.class.getName(), SUPER_ELITE_ENEMY_IMAGE);
        CLASSNAME_IMAGE_MAP.put(BossEnemy.class.getName(), BOSS_ENEMY_IMAGE);
        CLASSNAME_IMAGE_MAP.put(KamikazeEnemy.class.getName(), KAMIKAZE_ENEMY_IMAGE);
        CLASSNAME_IMAGE_MAP.put(SniperEnemy.class.getName(), SNIPER_ENEMY_IMAGE);
        CLASSNAME_IMAGE_MAP.put(TankEnemy.class.getName(), TANK_ENEMY_IMAGE);
        CLASSNAME_IMAGE_MAP.put(HeroBullet.class.getName(), HERO_BULLET_IMAGE);
        CLASSNAME_IMAGE_MAP.put(EnemyBullet.class.getName(), ENEMY_BULLET_IMAGE);
        CLASSNAME_IMAGE_MAP.put(BloodProp.class.getName(), BLOOD_PROP_IMAGE);
        CLASSNAME_IMAGE_MAP.put(BombProp.class.getName(), BOMB_PROP_IMAGE);
        CLASSNAME_IMAGE_MAP.put(BulletProp.class.getName(), BULLET_PROP_IMAGE);
        CLASSNAME_IMAGE_MAP.put(BulletPlusProp.class.getName(), BULLET_PLUS_PROP_IMAGE);
        CLASSNAME_IMAGE_MAP.put(ShieldProp.class.getName(), SHIELD_PROP_IMAGE);
        CLASSNAME_IMAGE_MAP.put(LaserProp.class.getName(), LASER_PROP_IMAGE);
        CLASSNAME_IMAGE_MAP.put(ScatterProp.class.getName(), SCATTER_PROP_IMAGE);
    }

    private static Bitmap scaleBitmap(Context context, int resId, float scale) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), resId, options);
        int width = Math.max(1, Math.round(bitmap.getWidth() * scale));
        int height = Math.max(1, Math.round(bitmap.getHeight() * scale));
        return Bitmap.createScaledBitmap(bitmap, width, height, true);
    }

    private static Bitmap scaleBitmap(Context context, int resId, int width, int height) {
        Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), resId);
        return Bitmap.createScaledBitmap(bitmap, width, height, true);
    }

    private static Bitmap tintBitmap(Bitmap source, float red, float green, float blue) {
        ColorMatrix matrix = new ColorMatrix(new float[]{
                red, 0, 0, 0, 0,
                0, green, 0, 0, 0,
                0, 0, blue, 0, 0,
                0, 0, 0, 1, 0
        });
        Bitmap result = Bitmap.createBitmap(source.getWidth(), source.getHeight(), source.getConfig());
        Canvas canvas = new Canvas(result);
        Paint paint = new Paint();
        paint.setColorFilter(new ColorMatrixColorFilter(matrix));
        canvas.drawBitmap(source, 0, 0, paint);
        return result;
    }

    public static Bitmap get(String className) {
        return CLASSNAME_IMAGE_MAP.get(className);
    }

    public static Bitmap get(Object object) {
        if (object == null) {
            return null;
        }
        return get(object.getClass().getName());
    }
}
