package com.example.uniconnect;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferencesManager {
    private static final String PREF_NAME = "uniconnect_prefs";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_OFFLINE_SYNC_ENABLED = "offline_sync_enabled";
    private static final String KEY_LAST_SYNC_TIME = "last_sync_time";
    private static final String KEY_API_BASE_URL = "api_base_url";

    private final SharedPreferences prefs;

    public PreferencesManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveUser(String name, String email) {
        prefs.edit()
                .putString(KEY_USER_NAME, name)
                .putString(KEY_USER_EMAIL, email)
                .apply();
    }

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "Admin User");
    }

    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, "admin@uniconnect.edu");
    }

    public void setOfflineSyncEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_OFFLINE_SYNC_ENABLED, enabled).apply();
    }

    public boolean isOfflineSyncEnabled() {
        return prefs.getBoolean(KEY_OFFLINE_SYNC_ENABLED, true);
    }

    public void setLastSyncTime(long timeMs) {
        prefs.edit().putLong(KEY_LAST_SYNC_TIME, timeMs).apply();
    }

    public long getLastSyncTime() {
        return prefs.getLong(KEY_LAST_SYNC_TIME, 0);
    }

    public void setApiBaseUrl(String url) {
        prefs.edit().putString(KEY_API_BASE_URL, url).apply();
    }

    public String getApiBaseUrl() {
        return prefs.getString(KEY_API_BASE_URL, "https://jsonplaceholder.typicode.com");
    }
}
