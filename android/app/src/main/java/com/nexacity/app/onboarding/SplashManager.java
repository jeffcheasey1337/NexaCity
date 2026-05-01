// ════════════════════════════════════════════════════════
// SplashManager.java — SplashScreen API + онбординг логика
// ════════════════════════════════════════════════════════
package com.nexacity.app.onboarding;

import android.content.Context;
import android.content.SharedPreferences;

public class SplashManager {

    private static final String PREFS           = "nexa_onboarding";
    private static final String KEY_DONE        = "onboarding_done";
    private static final String KEY_FIRST_OPEN  = "first_open_ms";

    public static boolean isOnboardingDone(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_DONE, false);
    }

    public static void markOnboardingDone(Context ctx) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_DONE, true).apply();
    }

    public static void recordFirstOpen(Context ctx) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (!prefs.contains(KEY_FIRST_OPEN)) {
            prefs.edit().putLong(KEY_FIRST_OPEN, System.currentTimeMillis()).apply();
        }
    }
}

// ════════════════════════════════════════════════════════
