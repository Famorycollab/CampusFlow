package com.example.campusflow.utils;

import android.app.Activity;
import android.content.Intent;
import com.example.campusflow.AdminActivity;
import com.example.campusflow.AgentActivity;
import com.example.campusflow.MainActivity;

public class Navigator {
    public static void openHome(Activity from, String role) {
        Class<?> target;
        if (Constants.ROLE_ADMIN.equals(role)) {
            target = AdminActivity.class;
        } else if (Constants.ROLE_AGENT.equals(role)) {
            target = AgentActivity.class;
        } else {
            target = MainActivity.class;
        }
        Intent intent = new Intent(from, target);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        from.startActivity(intent);
    }
}
