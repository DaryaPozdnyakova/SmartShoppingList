package com.example.smartshoppinglist.utils;


import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {

        String itemName = intent.getStringExtra("itemName");

        if (itemName == null) itemName = "Товар";

        NotificationHelper helper = new NotificationHelper(context);
        helper.showNotification(
                "Напоминание о покупке",
                "Пора купить: " + itemName
        );
    }
}





