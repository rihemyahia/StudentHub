package com.example.spoonful;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;

public class SubjectNotePersistant {
    private final DatabaseHelper dbHelper;

    public SubjectNotePersistant(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public long ajouter(int subjectId, int userId, String title, String content, String link,
                        String attachmentUri, String attachmentName) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try (Cursor owner = db.query(DatabaseHelper.TABLE_SUBJECTS,
                new String[]{DatabaseHelper.COL_ID},
                DatabaseHelper.COL_ID + "=? AND " + DatabaseHelper.COL_USER_ID + "=?",
                new String[]{String.valueOf(subjectId), String.valueOf(userId)},
                null, null, null)) {
            if (!owner.moveToFirst()) return -1;

            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COL_TASK_SUBJECT_ID, subjectId);
            values.put(DatabaseHelper.COL_USER_ID, userId);
            values.put(DatabaseHelper.COL_NOTE_TITLE, title);
            values.put(DatabaseHelper.COL_NOTE_CONTENT, content);
            values.put(DatabaseHelper.COL_NOTE_LINK, link);
            values.put(DatabaseHelper.COL_NOTE_CREATED_AT, System.currentTimeMillis());
            values.put(DatabaseHelper.COL_NOTE_PINNED, 0);
            values.put(DatabaseHelper.COL_NOTE_ATTACHMENT_URI, attachmentUri);
            values.put(DatabaseHelper.COL_NOTE_ATTACHMENT_NAME, attachmentName);
            return db.insert(DatabaseHelper.TABLE_SUBJECT_NOTES, null, values);
        } finally {
            db.close();
        }
    }

    public int modifier(int noteId, int subjectId, int userId, String title, String content,
                        String link, String attachmentUri, String attachmentName) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COL_NOTE_TITLE, title);
            values.put(DatabaseHelper.COL_NOTE_CONTENT, content);
            values.put(DatabaseHelper.COL_NOTE_LINK, link);
            values.put(DatabaseHelper.COL_NOTE_ATTACHMENT_URI, attachmentUri);
            values.put(DatabaseHelper.COL_NOTE_ATTACHMENT_NAME, attachmentName);
            return db.update(DatabaseHelper.TABLE_SUBJECT_NOTES, values,
                    DatabaseHelper.COL_ID + "=? AND " +
                            DatabaseHelper.COL_TASK_SUBJECT_ID + "=? AND " +
                            DatabaseHelper.COL_USER_ID + "=?",
                    new String[]{String.valueOf(noteId), String.valueOf(subjectId),
                            String.valueOf(userId)});
        } finally {
            db.close();
        }
    }

    public void setPinned(int noteId, int subjectId, int userId, boolean pinned) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COL_NOTE_PINNED, pinned ? 1 : 0);
            db.update(DatabaseHelper.TABLE_SUBJECT_NOTES, values,
                    DatabaseHelper.COL_ID + "=? AND " +
                            DatabaseHelper.COL_TASK_SUBJECT_ID + "=? AND " +
                            DatabaseHelper.COL_USER_ID + "=?",
                    new String[]{String.valueOf(noteId), String.valueOf(subjectId),
                            String.valueOf(userId)});
        } finally {
            db.close();
        }
    }

    public ArrayList<SubjectNote> getForSubject(int subjectId, int userId) {
        ArrayList<SubjectNote> notes = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String selection = DatabaseHelper.COL_TASK_SUBJECT_ID + "=? AND " +
                DatabaseHelper.COL_USER_ID + "=?";
        String[] args = {String.valueOf(subjectId), String.valueOf(userId)};

        try (Cursor cursor = db.query(DatabaseHelper.TABLE_SUBJECT_NOTES, null,
                selection, args, null, null,
                DatabaseHelper.COL_NOTE_PINNED + " DESC, " +
                        DatabaseHelper.COL_NOTE_CREATED_AT + " DESC")) {
            while (cursor.moveToNext()) {
                notes.add(new SubjectNote(
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_SUBJECT_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE_CONTENT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE_LINK)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE_CREATED_AT)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE_PINNED)) != 0,
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE_ATTACHMENT_URI)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE_ATTACHMENT_NAME))
                ));
            }
            return notes;
        } finally {
            db.close();
        }
    }

    public void supprimer(int noteId, int subjectId, int userId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            db.delete(DatabaseHelper.TABLE_SUBJECT_NOTES,
                    DatabaseHelper.COL_ID + "=? AND " +
                            DatabaseHelper.COL_TASK_SUBJECT_ID + "=? AND " +
                            DatabaseHelper.COL_USER_ID + "=?",
                    new String[]{String.valueOf(noteId), String.valueOf(subjectId),
                            String.valueOf(userId)});
        } finally {
            db.close();
        }
    }
}
