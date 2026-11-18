
package com.example.spoonful;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "gestion_comptes.db";
    public static final int DB_VERSION = 2;

    public static final String TABLE_USERS = "users";
    public static final String TABLE_SUBJECTS = "subjects";

    public static final String COL_ID = "id";

    public static final String COL_SUBJECTS_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_CODE = "code";
    public static final String COL_TEACHER = "teacher";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_USER_ID = "user_id";

    // colonnes de users
    public static final String COL_NOM = "nom";
    public static final String COL_PRENOM = "prenom";
    public static final String COL_EMAIL = "email";
    public static final String COL_PASSWORD = "password";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String sql = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NOM + " TEXT NOT NULL, " +
                COL_PRENOM + " TEXT NOT NULL, " +
                COL_EMAIL + " TEXT NOT NULL UNIQUE, " +
                COL_PASSWORD + " TEXT NOT NULL)";

        db.execSQL(sql);

        String sqlSubjects = "CREATE TABLE " + TABLE_SUBJECTS + " (" +
                COL_SUBJECTS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT NOT NULL, " +
                COL_CODE + " TEXT NOT NULL, " +
                COL_TEACHER + " TEXT, " +
                COL_DESCRIPTION + " TEXT, " +
                COL_USER_ID + " INTEGER NOT NULL, " +
                "FOREIGN KEY(" + COL_USER_ID + ") REFERENCES " +
                TABLE_USERS + "(" + COL_ID + "))";

        db.execSQL(sqlSubjects);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        if (oldVersion < 2) {

            String sqlSubjects = "CREATE TABLE " + TABLE_SUBJECTS + " (" +
                    COL_SUBJECTS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_NAME + " TEXT NOT NULL, " +
                    COL_CODE + " TEXT NOT NULL, " +
                    COL_TEACHER + " TEXT, " +
                    COL_DESCRIPTION + " TEXT, " +
                    COL_USER_ID + " INTEGER NOT NULL, " +
                    "FOREIGN KEY(" + COL_USER_ID + ") REFERENCES " +
                    TABLE_USERS + "(" + COL_ID + "))";

            db.execSQL(sqlSubjects);
        }
    }
}
