package com.example.spoonful;

import android.content.Intent;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

public class NavigationHelper {

    public static void setupBottomNav(AppCompatActivity activity, int currentTab, int userId) {
        View navHome = activity.findViewById(R.id.navHome);
        View navSubjects = activity.findViewById(R.id.navSubjects);
        View navTasks = activity.findViewById(R.id.navTasks);

        if (navHome != null && currentTab != 1) {
            navHome.setOnClickListener(v -> {
                Intent intent = new Intent(activity, HomeActivity.class);
                intent.putExtra("user_id", userId);
                activity.startActivity(intent);
                activity.finish();
            });
        }

        if (navSubjects != null && currentTab != 2) {
            navSubjects.setOnClickListener(v -> {
                Intent intent = new Intent(activity, SubjectsActivity.class);
                intent.putExtra("user_id", userId);
                activity.startActivity(intent);
                activity.finish();
            });
        }

        if (navTasks != null && currentTab != 3) {
            navTasks.setOnClickListener(v -> {
                Intent intent = new Intent(activity, TasksActivity.class);
                intent.putExtra("user_id", userId);
                activity.startActivity(intent);
                activity.finish();
            });
        }
    }
}
