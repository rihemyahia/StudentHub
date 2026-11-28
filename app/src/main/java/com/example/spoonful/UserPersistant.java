package com.example.spoonful;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class UserPersistant {

    private final DatabaseHelper dbHelper;

    public UserPersistant(Context contexte) {
        dbHelper = new DatabaseHelper(contexte);
    }

    public User findByEmail(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id, nom, prenom, email, password FROM " + DatabaseHelper.TABLE_USERS +
                        " WHERE " + DatabaseHelper.COL_EMAIL + " = ? LIMIT 1",
                new String[]{ email }
        );

        User user = null;
        if (cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4)
            );
        }

        cursor.close();
        db.close();
        return user;
    }


    public long ajouterUser(User user) {
        ContentValues cv = new ContentValues();
        cv.put(DatabaseHelper.COL_NOM, user.getNom());
        cv.put(DatabaseHelper.COL_PRENOM, user.getPrenom());
        cv.put(DatabaseHelper.COL_EMAIL, user.getEmail());
        String hashedPassword =
                PasswordUtils.hashPassword(user.getPassword());

        cv.put(DatabaseHelper.COL_PASSWORD, hashedPassword);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long id = db.insert(DatabaseHelper.TABLE_USERS, null, cv);
        db.close();
        return id;
    }



    public boolean emailExiste(String email) {

        SQLiteDatabase db=dbHelper.getReadableDatabase();
        Cursor cursor=db.rawQuery(

"select 1 from "+DatabaseHelper.TABLE_USERS+" where "+DatabaseHelper.COL_EMAIL+"=? Limit 1", new String[]{ email}
        );
        boolean exists = cursor.moveToFirst();
        cursor.close();
        db.close();
        return exists;




    }




}