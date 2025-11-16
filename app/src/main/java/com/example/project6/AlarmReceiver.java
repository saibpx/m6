package com.example.project6;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String medicineName = intent.getStringExtra("medicine_name");
        int notificationId = intent.getIntExtra("notification_id", 0);
        NotificationHelper notificationHelper = new NotificationHelper(context);
        notificationHelper.createNotification("Medicine Reminder", medicineName, notificationId);
    }
}
