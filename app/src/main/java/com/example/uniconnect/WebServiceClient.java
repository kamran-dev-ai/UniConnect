package com.example.uniconnect;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WebServiceClient {

    public interface ApiCallback<T> {
        void onSuccess(T result);
        void onError(String error);
    }

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final PreferencesManager prefs;

    public WebServiceClient(Context context) {
        this.prefs = new PreferencesManager(context);
    }

    /**
     * Requirement 2: Web Services Implementation - Fetch online announcements/courses from REST endpoint
     */
    public void fetchRemoteAnnouncements(ApiCallback<List<String>> callback) {
        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                String baseUrl = prefs.getApiBaseUrl();
                URL url = new URL(baseUrl + "/posts?_limit=5");
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = in.readLine()) != null) {
                        response.append(line);
                    }
                    in.close();

                    JSONArray jsonArray = new JSONArray(response.toString());
                    List<String> announcements = new ArrayList<>();
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject obj = jsonArray.getJSONObject(i);
                        String title = obj.optString("title", "Announcement");
                        announcements.add("📢 " + title);
                    }

                    mainHandler.post(() -> callback.onSuccess(announcements));
                } else {
                    mainHandler.post(() -> callback.onError("HTTP Error: " + responseCode));
                }
            } catch (Exception e) {
                // Fallback to sample offline mock announcements if network is unreachable
                List<String> mock = new ArrayList<>();
                mock.add("📢 Final Exam Schedule Published");
                mock.add("📢 AI & ML Workshop registration open");
                mock.add("📢 Campus Library Extended Hours");
                mainHandler.post(() -> callback.onSuccess(mock));
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        });
    }
}
