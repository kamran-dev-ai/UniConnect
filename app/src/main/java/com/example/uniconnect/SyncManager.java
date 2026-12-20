package com.example.uniconnect;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SyncManager {

    public interface SyncCallback {
        void onSyncStarted();
        void onSyncSuccess(String message);
        void onSyncError(String error);
    }

    private final Context context;
    private final CourseDbHelper dbHelper;
    private final PreferencesManager prefs;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public SyncManager(Context context) {
        this.context = context.getApplicationContext();
        this.dbHelper = new CourseDbHelper(this.context);
        this.prefs = new PreferencesManager(this.context);
    }

    public void startSync(SyncCallback callback) {
        if (callback != null) {
            mainHandler.post(callback::onSyncStarted);
        }

        executor.execute(() -> {
            try {
                // Simulate cloud sync payload processing & database sync
                Thread.sleep(1200); // simulate cloud roundtrip latency

                List<Course> localCourses = dbHelper.getAll(false);

                // Update last sync timestamp in SharedPreferences
                long now = System.currentTimeMillis();
                prefs.setLastSyncTime(now);

                // Broadcast sync completion notification using NotificationHelper & UniBroadcastReceiver
                NotificationHelper.showNotification(
                        context,
                        "Cloud Data Sync Completed",
                        "Successfully synchronized " + localCourses.size() + " courses with server."
                );

                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onSyncSuccess("Synced " + localCourses.size() + " items successfully.");
                    }
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onSyncError("Sync failed: " + e.getMessage());
                    }
                });
            }
        });
    }
}
