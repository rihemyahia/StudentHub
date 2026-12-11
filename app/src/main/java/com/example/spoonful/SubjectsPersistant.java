package com.example.spoonful;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class SubjectsPersistant {

    private final DatabaseHelper dbHelper;

    public SubjectsPersistant(Context contexte) {
        dbHelper = new DatabaseHelper(contexte);
    }

    public Subjects findById(int id) {
        Subjects s = null;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT * FROM " + DatabaseHelper.TABLE_SUBJECTS +
                " WHERE " + DatabaseHelper.COL_SUBJECTS_ID + "=?";
        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(id)});
        if (cursor.moveToFirst()) {
            s = new Subjects(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4),
                    cursor.getInt(5)
            );
        }
        cursor.close();
        db.close();
        return s;
    }

    public void supprimer(int id, int userId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(DatabaseHelper.TABLE_TACHE,
                    DatabaseHelper.COL_TASK_SUBJECT_ID + "=? AND " + DatabaseHelper.COL_USER_ID + "=?",
                    new String[]{String.valueOf(id), String.valueOf(userId)});
            db.delete(DatabaseHelper.TABLE_SUBJECTS,
                    DatabaseHelper.COL_SUBJECTS_ID + "=? AND " + DatabaseHelper.COL_USER_ID + "=?",
                    new String[]{String.valueOf(id), String.valueOf(userId)});
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    public void modifier(Subjects s, int userId) {
        String sql = "UPDATE " + DatabaseHelper.TABLE_SUBJECTS +
                " SET " + DatabaseHelper.COL_NAME + "=?, " +
                DatabaseHelper.COL_CODE + "=?, " +
                DatabaseHelper.COL_TEACHER + "=?, " +
                DatabaseHelper.COL_DESCRIPTION + "=? WHERE " +
                DatabaseHelper.COL_SUBJECTS_ID + "=? AND " +
                DatabaseHelper.COL_USER_ID + "=?";

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        db.execSQL(sql, new String[]{
                s.getName(),
                s.getCode(),
                s.getTeacher(),
                s.getDescription(),
                String.valueOf(s.getId()),
                String.valueOf(userId)
        });

        db.close();
    }
    public long ajouterSubjects(Subjects s) {
        ContentValues cv = new ContentValues();
        cv.put(DatabaseHelper.COL_NAME, s.getName());
        cv.put(DatabaseHelper.COL_DESCRIPTION, s.getDescription());
        cv.put(DatabaseHelper.COL_CODE, s.getCode());
        cv.put(DatabaseHelper.COL_TEACHER, s.getTeacher());
        cv.put(DatabaseHelper.COL_USER_ID, s.getUserId());


        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long id = db.insert(DatabaseHelper.TABLE_SUBJECTS, null, cv);
        db.close();
        return id;
    }


    public ArrayList<Subjects> getAll(int userId) {

        ArrayList<Subjects> subjects = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "select * from " + DatabaseHelper.TABLE_SUBJECTS + " where " + DatabaseHelper.COL_USER_ID + "=?";

        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(userId)});
        while (cursor.moveToNext()) {
            Subjects s = new Subjects(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4),
                    cursor.getInt(5)
            );
            subjects.add(s);
        }
        cursor.close();
        db.close();

        return subjects;
    }
}
