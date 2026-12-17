package com.airplat.app.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Central SQLite schema for Air Plat. All application data lives in this
 * single local database file (internal app storage); nothing is synced
 * off-device and no network code exists anywhere near this class.
 *
 * Phase 1 only defines the schema. Repositories with real CRUD methods
 * (TaskRepository, NoteRepository, ...) are added in the phases that
 * implement each feature, so this class stays a stable foundation that
 * later phases build on rather than rewrite.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "airplat.db";
    private static final int DATABASE_VERSION = 1;

    private static volatile DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE categories (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "type TEXT NOT NULL, " +
                "color TEXT)");

        db.execSQL("CREATE TABLE tasks (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "description TEXT, " +
                "due_date INTEGER, " +
                "priority INTEGER DEFAULT 0, " +
                "category_id INTEGER, " +
                "is_completed INTEGER DEFAULT 0, " +
                "created_at INTEGER NOT NULL, " +
                "FOREIGN KEY(category_id) REFERENCES categories(id))");

        db.execSQL("CREATE TABLE notes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "content TEXT, " +
                "category_id INTEGER, " +
                "is_favorite INTEGER DEFAULT 0, " +
                "created_at INTEGER NOT NULL, " +
                "updated_at INTEGER NOT NULL, " +
                "FOREIGN KEY(category_id) REFERENCES categories(id))");

        db.execSQL("CREATE TABLE calendar_events (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "description TEXT, " +
                "start_time INTEGER NOT NULL, " +
                "end_time INTEGER, " +
                "reminder_minutes_before INTEGER, " +
                "created_at INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE transactions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "amount REAL NOT NULL, " +
                "type TEXT NOT NULL, " +
                "category_id INTEGER, " +
                "note TEXT, " +
                "transaction_date INTEGER NOT NULL, " +
                "FOREIGN KEY(category_id) REFERENCES categories(id))");

        db.execSQL("CREATE TABLE habits (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "target_frequency TEXT, " +
                "created_at INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE habit_records (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "habit_id INTEGER NOT NULL, " +
                "record_date INTEGER NOT NULL, " +
                "is_completed INTEGER DEFAULT 1, " +
                "FOREIGN KEY(habit_id) REFERENCES habits(id))");

        db.execSQL("CREATE TABLE app_settings (" +
                "key TEXT PRIMARY KEY, " +
                "value TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // No migrations yet at version 1. Future phases add ALTER TABLE /
        // versioned migration steps here instead of dropping tables, so the
        // user's local data always survives an app update.
    }
}
