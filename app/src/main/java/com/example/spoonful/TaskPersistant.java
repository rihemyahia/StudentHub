
package com.example.spoonful;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;

public class TaskPersistant {

    private final DatabaseHelper dbHelper;

    public TaskPersistant(Context contexte) {
        dbHelper = new DatabaseHelper(contexte);
    }

    // Ajouter une tâche
    public long ajouterTask(Task t) {

        ContentValues cv = new ContentValues();

        cv.put(DatabaseHelper.COL_TASK_TITLE, t.getTitle());
        cv.put(DatabaseHelper.COL_TASK_DESCRIPTION, t.getDescription());
        cv.put(DatabaseHelper.COL_TASK_DUE_DATE, t.getDueDate());
        cv.put(DatabaseHelper.COL_TASK_PRIORITY, t.getPriority());
        cv.put(DatabaseHelper.COL_TASK_STATUS, t.getStatus());
        cv.put(DatabaseHelper.COL_TASK_SUBJECT_ID, t.getSubjectId());
        cv.put(DatabaseHelper.COL_USER_ID, t.getUserId());

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        long id = db.insert(DatabaseHelper.TABLE_TACHE, null, cv);

        db.close();

        return id;
    }
    // Récupérer toutes les tâches d'un utilisateur
    public ArrayList<Task> getAll(int userId) {

        ArrayList<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql = "SELECT T.*, S." + DatabaseHelper.COL_NAME +
                " AS subject_name " +
                " FROM " + DatabaseHelper.TABLE_TACHE + " T " +
                " JOIN " + DatabaseHelper.TABLE_SUBJECTS + " S " +
                " ON T." + DatabaseHelper.COL_TASK_SUBJECT_ID +
                " = S." + DatabaseHelper.COL_SUBJECTS_ID +
                " AND T." + DatabaseHelper.COL_USER_ID +
                " = S." + DatabaseHelper.COL_USER_ID +
                " WHERE T." + DatabaseHelper.COL_USER_ID + "=?";

        Cursor cursor = db.rawQuery(sql,
                new String[]{String.valueOf(userId)});

        while (cursor.moveToNext()) {

            Task t = new Task(
                    cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_TITLE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_DESCRIPTION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_DUE_DATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_PRIORITY)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_STATUS)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_SUBJECT_ID)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID))
            );

            t.setSubjectName(
                    cursor.getString(cursor.getColumnIndexOrThrow("subject_name"))
            );

            tasks.add(t);
        }

        cursor.close();
        db.close();

        return tasks;
    }  // Récupérer toutes les tâches d'un utilisateur
    public String getSubjectName(int subjectId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + DatabaseHelper.COL_NAME +
                        " FROM " + DatabaseHelper.TABLE_SUBJECTS +
                        " WHERE " + DatabaseHelper.COL_ID + "=?",
                new String[]{String.valueOf(subjectId)}
        );

        String name = null;

        if (cursor.moveToFirst()) {
            name = cursor.getString(0);
        }

        cursor.close();
        db.close();

        return name;
    }
    public Task findById(int id, int userId) {

        Task t = null;
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql = "SELECT T.*, S." + DatabaseHelper.COL_NAME +
                " AS subject_name " +
                " FROM " + DatabaseHelper.TABLE_TACHE + " T " +
                " JOIN " + DatabaseHelper.TABLE_SUBJECTS + " S " +
                " ON T." + DatabaseHelper.COL_TASK_SUBJECT_ID +
                " = S." + DatabaseHelper.COL_SUBJECTS_ID +
                " AND T." + DatabaseHelper.COL_USER_ID +
                " = S." + DatabaseHelper.COL_USER_ID +
                " WHERE T." + DatabaseHelper.COL_ID + "=? AND T." +
                DatabaseHelper.COL_USER_ID + "=?";

        Cursor cursor = db.rawQuery(sql, new String[]{
                String.valueOf(id),
                String.valueOf(userId)
        });

        if (cursor.moveToFirst()) {

            t = new Task(
                    cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_TITLE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_DESCRIPTION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_DUE_DATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_PRIORITY)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_STATUS)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_SUBJECT_ID)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID))
            );

            t.setSubjectName(
                    cursor.getString(cursor.getColumnIndexOrThrow("subject_name"))
            );
        }

        cursor.close();
        db.close();

        return t;
    }
    // Modifier une tâche
    public void modifier(Task t, int userId) {

        String sql = "UPDATE " + DatabaseHelper.TABLE_TACHE +
                " SET " + DatabaseHelper.COL_TASK_TITLE + "=?, " +
                DatabaseHelper.COL_TASK_DESCRIPTION + "=?, " +
                DatabaseHelper.COL_TASK_DUE_DATE + "=?, " +
                DatabaseHelper.COL_TASK_PRIORITY + "=?, " +
                DatabaseHelper.COL_TASK_STATUS + "=?, " +
                DatabaseHelper.COL_TASK_SUBJECT_ID + "=? WHERE " +
                DatabaseHelper.COL_ID + "=? AND " +
                DatabaseHelper.COL_USER_ID + "=?";

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        db.execSQL(sql, new String[]{
                t.getTitle(),
                t.getDescription(),
                t.getDueDate(),
                t.getPriority(),
                t.getStatus(),
                String.valueOf(t.getSubjectId()),
                String.valueOf(t.getId()),
                String.valueOf(userId)
        });

        db.close();
    }

    // Supprimer une tâche
    public void supprimer(int id, int userId) {

        String sql = "DELETE FROM " + DatabaseHelper.TABLE_TACHE +
                " WHERE " + DatabaseHelper.COL_ID + "=? AND " +
                DatabaseHelper.COL_USER_ID + "=?";

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        db.execSQL(sql, new String[]{
                String.valueOf(id),
                String.valueOf(userId)
        });

        db.close();
    }
}
