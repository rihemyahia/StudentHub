
package com.example.spoonful;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "gestion_comptes.db";
    public static final int DB_VERSION = 6;

    public static final String TABLE_USERS = "users";
    public static final String TABLE_SUBJECTS = "subjects";
    public static final String TABLE_TACHE = "taches";
    public static final String TABLE_SUBJECT_NOTES = "subject_notes";


    public static final String COL_ID = "id";

    public static final String COL_SUBJECTS_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_CODE = "code";
    public static final String COL_TEACHER = "teacher";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_USER_ID = "user_id";
    // colonnes de TACHES
    public static final String COL_TASK_TITLE = "title";
    public static final String COL_TASK_DESCRIPTION = "description";
    public static final String COL_TASK_DUE_DATE = "due_date";
    public static final String COL_TASK_PRIORITY = "priority";
    public static final String COL_TASK_STATUS = "status";
    public static final String COL_TASK_SUBJECT_ID = "subject_id";





    // colonnes de users
    public static final String COL_NOM = "nom";
    public static final String COL_PRENOM = "prenom";
    public static final String COL_EMAIL = "email";
    public static final String COL_PASSWORD = "password";

    public static final String COL_NOTE_TITLE = "title";
    public static final String COL_NOTE_CONTENT = "content";
    public static final String COL_NOTE_LINK = "link";
    public static final String COL_NOTE_CREATED_AT = "created_at";
    public static final String COL_NOTE_PINNED = "pinned";
    public static final String COL_NOTE_ATTACHMENT_URI = "attachment_uri";
    public static final String COL_NOTE_ATTACHMENT_NAME = "attachment_name";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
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


        String sqlTache = "CREATE TABLE " + TABLE_TACHE + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TASK_TITLE + " TEXT NOT NULL, " +
                COL_TASK_DESCRIPTION + " TEXT, " +
                COL_TASK_DUE_DATE + " TEXT, " +
                COL_TASK_PRIORITY + " TEXT, " +
                COL_TASK_STATUS + " TEXT, " +
                COL_TASK_SUBJECT_ID + " INTEGER NOT NULL, " +
                COL_USER_ID + " INTEGER NOT NULL, " +
                "FOREIGN KEY(" + COL_TASK_SUBJECT_ID + ") REFERENCES " +
                TABLE_SUBJECTS + "(" + COL_ID + "), " +
                "FOREIGN KEY(" + COL_USER_ID + ") REFERENCES " +
                TABLE_USERS + "(" + COL_ID + "))";

        db.execSQL(sqlTache);

        createSubjectNotesTable(db);



    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        if (oldVersion < 3) {
            String sqlTache = "CREATE TABLE " + TABLE_TACHE + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_TASK_TITLE + " TEXT NOT NULL, " +
                    COL_TASK_DESCRIPTION + " TEXT, " +
                    COL_TASK_DUE_DATE + " TEXT, " +
                    COL_TASK_PRIORITY + " TEXT, " +
                    COL_TASK_STATUS + " TEXT, " +
                    COL_TASK_SUBJECT_ID + " INTEGER NOT NULL, " +
                    COL_USER_ID + " INTEGER NOT NULL, " +
                    "FOREIGN KEY(" + COL_TASK_SUBJECT_ID + ") REFERENCES " +
                    TABLE_SUBJECTS + "(" + COL_ID + "), " +
                    "FOREIGN KEY(" + COL_USER_ID + ") REFERENCES " +
                    TABLE_USERS + "(" + COL_ID + "))";

            db.execSQL(sqlTache);
        }

        if (oldVersion < 5) {
            createSubjectNotesTable(db);
        } else if (oldVersion < 6) {
            db.execSQL("ALTER TABLE " + TABLE_SUBJECT_NOTES +
                    " ADD COLUMN " + COL_NOTE_PINNED + " INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE " + TABLE_SUBJECT_NOTES +
                    " ADD COLUMN " + COL_NOTE_ATTACHMENT_URI + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_SUBJECT_NOTES +
                    " ADD COLUMN " + COL_NOTE_ATTACHMENT_NAME + " TEXT");
        }
    }

    private void createSubjectNotesTable(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_SUBJECT_NOTES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TASK_SUBJECT_ID + " INTEGER NOT NULL, " +
                COL_USER_ID + " INTEGER NOT NULL, " +
                COL_NOTE_TITLE + " TEXT NOT NULL, " +
                COL_NOTE_CONTENT + " TEXT NOT NULL, " +
                COL_NOTE_LINK + " TEXT, " +
                COL_NOTE_CREATED_AT + " INTEGER NOT NULL, " +
                COL_NOTE_PINNED + " INTEGER NOT NULL DEFAULT 0, " +
                COL_NOTE_ATTACHMENT_URI + " TEXT, " +
                COL_NOTE_ATTACHMENT_NAME + " TEXT, " +
                "FOREIGN KEY(" + COL_TASK_SUBJECT_ID + ") REFERENCES " +
                TABLE_SUBJECTS + "(" + COL_ID + ") ON DELETE CASCADE, " +
                "FOREIGN KEY(" + COL_USER_ID + ") REFERENCES " +
                TABLE_USERS + "(" + COL_ID + ") ON DELETE CASCADE)";
        db.execSQL(sql);
    }

}
