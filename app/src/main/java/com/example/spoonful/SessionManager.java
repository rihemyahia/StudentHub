package com.example.spoonful;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "SpoonfulSession";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_PRENOM = "prenom";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_LOGGED_IN = "logged_in";

    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // Save the user's session after successful login
    public void createSession(int userId, String prenom, String email) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_PRENOM, prenom);
        editor.putString(KEY_EMAIL, email);
        editor.putBoolean(KEY_LOGGED_IN, true);
        editor.apply();
    }

    // Check if the user is already logged in
    public boolean isLoggedIn() {
        return preferences.getBoolean(KEY_LOGGED_IN, false);
    }

    public int getUserId() {
        return preferences.getInt(KEY_USER_ID, -1);
    }

    public String getPrenom() {
        return preferences.getString(KEY_PRENOM, "");
    }

    // Get the connected user's email
    public String getEmail() {
        return preferences.getString(KEY_EMAIL, null);
    }

    // Disconnect the user
    public void logout() {
        preferences.edit().clear().apply();
    }
}
