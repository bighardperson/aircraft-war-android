package edu.hitsz.record;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class RecordDbHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "aircraft_rank.db";
    public static final int DB_VERSION = 1;
    public static final String TABLE_NAME = "rank_record";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_PLAYER_NAME = "player_name";
    public static final String COLUMN_SCORE = "score";
    public static final String COLUMN_TIME = "record_time";
    public static final String COLUMN_GAME_MODE = "game_mode";

    private static volatile RecordDbHelper instance;

    public static RecordDbHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (RecordDbHelper.class) {
                if (instance == null) {
                    instance = new RecordDbHelper(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    private RecordDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " ("
                        + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + COLUMN_PLAYER_NAME + " TEXT NOT NULL, "
                        + COLUMN_SCORE + " INTEGER NOT NULL, "
                        + COLUMN_TIME + " TEXT NOT NULL, "
                        + COLUMN_GAME_MODE + " TEXT NOT NULL"
                        + ")"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }
}
