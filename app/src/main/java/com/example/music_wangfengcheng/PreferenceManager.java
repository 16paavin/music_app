package com.example.music_wangfengcheng;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceManager {
    private static final String PREF_NAME = "MusicPlayerPrefs";
    private static final String KEY_PRIVACY_ACCEPTED = "privacy_accepted";

    private final SharedPreferences preferences;

    public PreferenceManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public boolean isPrivacyAccepted() {
        return preferences.getBoolean(KEY_PRIVACY_ACCEPTED, false);
    }

    public void setPrivacyAccepted(boolean accepted) {
        preferences.edit().putBoolean(KEY_PRIVACY_ACCEPTED, accepted).apply();
    }
}