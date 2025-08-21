package com.example.tourease.utils;

import android.content.Context;
import android.content.SharedPreferences;
public class PrefManager {
    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;

    public PrefManager(Context context) {
        pref = context.getSharedPreferences("introPrefs", Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public boolean isFirstTimeLaunch() {
        return pref.getBoolean("isFirstTime", true);
    }

    public void setFirstTimeLaunch(boolean isFirstTime) {
        editor.putBoolean("isFirstTime", isFirstTime);
        editor.apply();
    }
}
