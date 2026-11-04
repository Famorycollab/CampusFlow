package com.example.campusflow.utils;

import android.app.Activity;
import android.graphics.Color;
import android.view.Window;
import androidx.core.view.WindowCompat;

public class UiUtils {
    public static void lightStatusBar(Activity a) {
        Window w = a.getWindow();
        w.setStatusBarColor(Color.WHITE);
        WindowCompat.getInsetsController(w, w.getDecorView()).setAppearanceLightStatusBars(true);
    }
}
