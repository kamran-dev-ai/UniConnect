package com.example.uniconnect;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class CourseDbHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "uniconnect.db";
    private static final int DB_VERSION = 1;
    private static final String T = "courses";

    public CourseDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "code TEXT NOT NULL, " +
                "title TEXT NOT NULL, " +
                "instructor TEXT NOT NULL, " +
                "credits INTEGER NOT NULL, " +
                "favourite INTEGER NOT NULL DEFAULT 0)");

        seedInitialCourses(db);
    }

    private void seedInitialCourses(SQLiteDatabase db) {
        insertWithDb(db, new Course("AI-3101", "Mobile App Development", "Mr. Muhammad Azhar", 3, true));
        insertWithDb(db, new Course("AI-3105", "Machine Learning", "Mr. Ali Hassan", 3, false));
        insertWithDb(db, new Course("AI-3204", "Artificial Neural Networks", "Dr. Sara Ahmed", 3, false));
        insertWithDb(db, new Course("AI-3302", "Natural Language Processing", "Hina Javed", 3, false));
        insertWithDb(db, new Course("CS-2401", "Software Engineering", "Mr. Bilal Khan", 3, false));
        insertWithDb(db, new Course("AI-3110", "Machine Learning Lab", "Lab Instructor", 1, false));
    }

    private long insertWithDb(SQLiteDatabase db, Course course) {
        return db.insert(T, null, toValues(course));
    }

    private ContentValues toValues(Course course) {
        ContentValues cv = new ContentValues();
        cv.put("code", course.code);
        cv.put("title", course.title);
        cv.put("instructor", course.instructor);
        cv.put("credits", course.credits);
        cv.put("favourite", course.favourite ? 1 : 0);
        return cv;
    }

    /** READ: sortAz = true orders by title, otherwise favourites first then code. */
    public List<Course> getAll(boolean sortAz) {
        List<Course> list = new ArrayList<>();
        String order = sortAz ? "title COLLATE NOCASE ASC" : "favourite DESC, code ASC";
        try (Cursor c = getReadableDatabase().query(T, null, null, null, null, null, order)) {
            while (c.moveToNext()) {
                list.add(new Course(
                        c.getLong(c.getColumnIndexOrThrow("id")),
                        c.getString(c.getColumnIndexOrThrow("code")),
                        c.getString(c.getColumnIndexOrThrow("title")),
                        c.getString(c.getColumnIndexOrThrow("instructor")),
                        c.getInt(c.getColumnIndexOrThrow("credits")),
                        c.getInt(c.getColumnIndexOrThrow("favourite")) == 1
                ));
            }
        }
        return list;
    }

    /** CREATE */
    public long insert(Course course) {
        return getWritableDatabase().insert(T, null, toValues(course));
    }

    /** UPDATE */
    public void update(Course course) {
        getWritableDatabase().update(T, toValues(course), "id=?",
                new String[]{String.valueOf(course.id)});
    }

    /** DELETE */
    public void delete(long id) {
        getWritableDatabase().delete(T, "id=?", new String[]{String.valueOf(id)});
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + T);
        onCreate(db);
    }
}
