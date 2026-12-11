package com.example.todoapp.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Same database name and schema as the Flutter version (db_eltodo). */
public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "db_eltodo";
    private static final int DB_VERSION = 1;

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE categories(id INTEGER PRIMARY KEY, name TEXT, description TEXT)");
        db.execSQL("CREATE TABLE TODO(id INTEGER PRIMARY KEY, title TEXT, description TEXT, "
                + "category TEXT, todoDate TEXT, isFinished INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // No migrations yet.
    }
}
