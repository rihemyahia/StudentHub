package com.example.spoonful;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class TaskReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String title = intent.getStringExtra("task_title");
        String dueDate = intent.getStringExtra("due_date");

        if (title == null) title = "Devoir à rendre !";
        if (dueDate == null) dueDate = "";

        NotificationHelper.sendTaskReminder(context, title, dueDate);
    }
}
