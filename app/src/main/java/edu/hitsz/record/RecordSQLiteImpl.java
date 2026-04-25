package edu.hitsz.record;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class RecordSQLiteImpl implements DAO {
    private final RecordDbHelper dbHelper;

    public RecordSQLiteImpl(Context context) {
        this.dbHelper = RecordDbHelper.getInstance(context.getApplicationContext());
    }

    @Override
    public List<Record> getLeaderBoard() {
        List<Record> records = new ArrayList<>();
        SQLiteDatabase database = dbHelper.getReadableDatabase();
        Cursor cursor = database.query(
                RecordDbHelper.TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                RecordDbHelper.COLUMN_SCORE + " DESC, "
                        + RecordDbHelper.COLUMN_TIME + " ASC, "
                        + RecordDbHelper.COLUMN_ID + " ASC"
        );
        try {
            int idIndex = cursor.getColumnIndexOrThrow(RecordDbHelper.COLUMN_ID);
            int nameIndex = cursor.getColumnIndexOrThrow(RecordDbHelper.COLUMN_PLAYER_NAME);
            int scoreIndex = cursor.getColumnIndexOrThrow(RecordDbHelper.COLUMN_SCORE);
            int timeIndex = cursor.getColumnIndexOrThrow(RecordDbHelper.COLUMN_TIME);
            int modeIndex = cursor.getColumnIndexOrThrow(RecordDbHelper.COLUMN_GAME_MODE);
            int place = 1;
            while (cursor.moveToNext()) {
                Record record = new Record();
                record.setId(cursor.getLong(idIndex));
                record.setPlace(place++);
                record.setPlayerName(cursor.getString(nameIndex));
                record.setScore(cursor.getInt(scoreIndex));
                record.setTime(cursor.getString(timeIndex));
                record.setGameMode(cursor.getString(modeIndex));
                records.add(record);
            }
        } finally {
            cursor.close();
        }
        return records;
    }

    @Override
    public long doAdd(Record record) {
        if (record == null) {
            return -1L;
        }
        SQLiteDatabase database = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(RecordDbHelper.COLUMN_PLAYER_NAME, record.getPlayerName());
        values.put(RecordDbHelper.COLUMN_SCORE, record.getScore());
        values.put(RecordDbHelper.COLUMN_TIME, record.getTime());
        values.put(RecordDbHelper.COLUMN_GAME_MODE, record.getGameMode());
        return database.insert(RecordDbHelper.TABLE_NAME, null, values);
    }

    @Override
    public int doDelete(Record record) {
        if (record == null) {
            return 0;
        }
        SQLiteDatabase database = dbHelper.getWritableDatabase();
        if (record.getId() > 0) {
            return database.delete(
                    RecordDbHelper.TABLE_NAME,
                    RecordDbHelper.COLUMN_ID + "=?",
                    new String[]{String.valueOf(record.getId())}
            );
        }
        return database.delete(
                RecordDbHelper.TABLE_NAME,
                RecordDbHelper.COLUMN_PLAYER_NAME + "=? AND "
                        + RecordDbHelper.COLUMN_SCORE + "=? AND "
                        + RecordDbHelper.COLUMN_TIME + "=? AND "
                        + RecordDbHelper.COLUMN_GAME_MODE + "=?",
                new String[]{
                        record.getPlayerName(),
                        String.valueOf(record.getScore()),
                        record.getTime(),
                        record.getGameMode()
                }
        );
    }
}
