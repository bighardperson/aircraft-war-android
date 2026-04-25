package edu.hitsz.settings;

import android.content.Context;
import android.content.SharedPreferences;

public final class UserPreferences {
    private static final String PREF_NAME = "aircraft_war_prefs";
    private static final String KEY_SOUND_ENABLED = "sound_enabled";
    private static final String KEY_AUTO_SYNC_ENABLED = "auto_sync_enabled";
    private static final String KEY_PLAYER_NAME = "player_name";
    private static final String KEY_CACHED_INTEL = "cached_intel";
    private static final String KEY_LAST_SYNC_SUMMARY = "last_sync_summary";
    private static final String KEY_LAST_NETWORK_SUMMARY = "last_network_summary";
    private static final String KEY_HIGH_FPS_ENABLED = "high_fps_enabled";

    private UserPreferences() {
    }

    public static boolean isSoundEnabled(Context context) {
        return prefs(context).getBoolean(KEY_SOUND_ENABLED, true);
    }

    public static void setSoundEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply();
    }

    public static boolean isAutoSyncEnabled(Context context) {
        return prefs(context).getBoolean(KEY_AUTO_SYNC_ENABLED, false);
    }

    public static void setAutoSyncEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_AUTO_SYNC_ENABLED, enabled).apply();
    }

    public static String getPlayerName(Context context) {
        return prefs(context).getString(KEY_PLAYER_NAME, "");
    }

    public static void setPlayerName(Context context, String playerName) {
        prefs(context).edit().putString(KEY_PLAYER_NAME, playerName == null ? "" : playerName.trim()).apply();
    }

    public static String getCachedIntel(Context context) {
        return prefs(context).getString(KEY_CACHED_INTEL, "等待获取在线战区情报");
    }

    public static void setCachedIntel(Context context, String intel) {
        prefs(context).edit().putString(KEY_CACHED_INTEL, intel == null ? "" : intel.trim()).apply();
    }

    public static String getLastSyncSummary(Context context) {
        return prefs(context).getString(KEY_LAST_SYNC_SUMMARY, "尚未进行在线同步");
    }

    public static void setLastSyncSummary(Context context, String summary) {
        prefs(context).edit().putString(KEY_LAST_SYNC_SUMMARY, summary == null ? "" : summary.trim()).apply();
    }

    public static String getLastNetworkSummary(Context context) {
        return prefs(context).getString(KEY_LAST_NETWORK_SUMMARY, "尚未检测网络状态");
    }

    public static void setLastNetworkSummary(Context context, String summary) {
        prefs(context).edit().putString(KEY_LAST_NETWORK_SUMMARY, summary == null ? "" : summary.trim()).apply();
    }

    public static boolean isHighFpsEnabled(Context context) {
        return prefs(context).getBoolean(KEY_HIGH_FPS_ENABLED, false);
    }

    public static void setHighFpsEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_HIGH_FPS_ENABLED, enabled).apply();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }
}
