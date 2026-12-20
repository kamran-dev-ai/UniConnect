package com.example.uniconnect;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class UniBroadcastReceiver extends BroadcastReceiver {

    public static final String ACTION_ALERT = "com.example.uniconnect.ACTION_ALERT";
    public static final String ACTION_SYNC_COMPLETE = "com.example.uniconnect.ACTION_SYNC_COMPLETE";
    public static final String EXTRA_MESSAGE = "extra_message";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) return;

        String action = intent.getAction();
        String msg = intent.getStringExtra(EXTRA_MESSAGE);
        if (msg == null) msg = "UniConnect System Broadcast Event";

        if (ACTION_ALERT.equals(action)) {
            Toast.makeText(context, "📢 Instant Alert: " + msg, Toast.LENGTH_LONG).show();
            NotificationHelper.showNotification(context, "Instant Campus Alert", msg);
        } else if (ACTION_SYNC_COMPLETE.equals(action)) {
            Toast.makeText(context, "🔄 Sync Broadcast: Data updated", Toast.LENGTH_SHORT).show();
            NotificationHelper.showNotification(context, "Data Sync Broadcast", msg);
        }
    }
}
