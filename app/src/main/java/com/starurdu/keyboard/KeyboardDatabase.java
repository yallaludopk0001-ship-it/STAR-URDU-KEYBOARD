
package com.starurdu.keyboard;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class KeyboardDatabase extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "star_keyboard.db";
    private static final int DATABASE_VERSION = 1;

    public KeyboardDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(
            "CREATE TABLE IF NOT EXISTS words (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "word TEXT NOT NULL UNIQUE," +
            "frequency INTEGER DEFAULT 1)"
        );
    }

    @Override
    public void onUpgrade(
        SQLiteDatabase db,
        int oldVersion,
        int newVersion
    ) {
        // Future database upgrades
    }

    public void saveWord(String word) {

        if (word == null || word.trim().isEmpty()) {
            return;
        }

        SQLiteDatabase db = getWritableDatabase();

        db.execSQL(
            "INSERT OR IGNORE INTO words(word, frequency) VALUES(?, 1)",
            new Object[]{word.trim()}
        );

        db.execSQL(
            "UPDATE words SET frequency = frequency + 1 WHERE word = ?",
            new Object[]{word.trim()}
        );
    }
}
