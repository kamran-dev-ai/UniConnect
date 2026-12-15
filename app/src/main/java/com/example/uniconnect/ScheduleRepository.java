package com.example.uniconnect;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ScheduleRepository {

    public static List<ScheduleItem> load(Context context, String dayFilter) {
        List<ScheduleItem> items = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(readAsset(context, "schedule.json"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                String day = o.getString("day");
                if (dayFilter == null || dayFilter.equalsIgnoreCase("All days") || dayFilter.equalsIgnoreCase(day)) {
                    items.add(new ScheduleItem(
                            day,
                            o.getString("time"),
                            o.getString("course"),
                            o.getString("room"),
                            o.optString("type", "Lecture")
                    ));
                }
            }
        } catch (IOException | JSONException e) {
            e.printStackTrace();
        }
        return items;
    }

    private static String readAsset(Context context, String name) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                context.getAssets().open(name), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }
}