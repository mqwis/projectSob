package com.example.cursq.storage;

import android.content.Context;
import android.content.SharedPreferences;

/** Сессия пользователя: токен и данные профиля. */
public class AuthStore {

    private static final String PREFS = "auth";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_LOGIN = "login";
    private static final String KEY_NAME = "name";
    private static final String KEY_USER_ID = "userId";

    private final SharedPreferences prefs;

    public AuthStore(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public String getLogin() {
        return prefs.getString(KEY_LOGIN, "");
    }

    public String getName() {
        return prefs.getString(KEY_NAME, "");
    }

    public long getUserId() {
        return prefs.getLong(KEY_USER_ID, -1);
    }

    public boolean isLoggedIn() {
        return getToken() != null;
    }

    public void save(String token, String login, String name, long userId) {
        prefs.edit()
                .putString(KEY_TOKEN, token)
                .putString(KEY_LOGIN, login)
                .putString(KEY_NAME, name)
                .putLong(KEY_USER_ID, userId)
                .apply();
    }

    public void clear() {
        prefs.edit().clear().apply();
    }

    /** Статические методы для OkHttp-интерцептора, которому недоступен Activity-контекст. */
    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static String token(Context context) {
        return prefs(context).getString(KEY_TOKEN, null);
    }
}
