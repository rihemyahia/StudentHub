package com.example.spoonful;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Nom et version de la base
    public static final String DB_NAME = "gestion_comptes.db";
    public static final int DB_VERSION = 1;

    // Table + colonnes (conformes au TP et à la classe User)
    public static final String TABLE_USERS = "users";
    public static final String COL_ID       = "id";
    public static final String COL_NOM      = "nom";
    public static final String COL_PRENOM   = "prenom";
    public static final String COL_EMAIL    = "email";
    public static final String COL_PASSWORD = "password";

    // Constructeur : le null = CursorFactory (pas besoin, on utilise le comportement par défaut)
    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_USERS + " ("
                + COL_ID       + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NOM      + " TEXT NOT NULL, "
                + COL_PRENOM   + " TEXT NOT NULL, "
                + COL_EMAIL    + " TEXT NOT NULL UNIQUE, "
                + COL_PASSWORD + " TEXT NOT NULL)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }
}