package com.example.uniconnect;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;

public class CourseDetailActivity extends AppCompatActivity {

    public static final String EXTRA_COURSE = "extra_course";
    private Course course;
    private CourseDbHelper dbHelper;
    private TextView tvDetailFavStatus;
    private MaterialButton btnToggleFav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            }
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        dbHelper = new CourseDbHelper(this);
        course = (Course) getIntent().getSerializableExtra(EXTRA_COURSE);

        if (course == null) {
            Toast.makeText(this, "Course not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView tvDetailCode = findViewById(R.id.tvDetailCode);
        TextView tvDetailTitle = findViewById(R.id.tvDetailTitle);
        TextView tvDetailInstructor = findViewById(R.id.tvDetailInstructor);
        TextView tvDetailCredits = findViewById(R.id.tvDetailCredits);
        tvDetailFavStatus = findViewById(R.id.tvDetailFavStatus);
        btnToggleFav = findViewById(R.id.btnToggleFav);

        tvDetailCode.setText(course.code);
        tvDetailTitle.setText(course.title);
        tvDetailInstructor.setText("Instructor: " + course.instructor);
        tvDetailCredits.setText(String.valueOf(course.credits));

        updateFavUI();

        btnToggleFav.setOnClickListener(v -> {
            course.favourite = !course.favourite;
            dbHelper.update(course);
            updateFavUI();
            Toast.makeText(this, course.favourite ? "Added to Favourites" : "Removed from Favourites", Toast.LENGTH_SHORT).show();
        });
    }

    private void updateFavUI() {
        if (course.favourite) {
            tvDetailFavStatus.setText("Yes ⭐");
            tvDetailFavStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            btnToggleFav.setText("Remove from Favourites");
        } else {
            tvDetailFavStatus.setText("No");
            tvDetailFavStatus.setTextColor(getResources().getColor(android.R.color.darker_gray));
            btnToggleFav.setText("Add to Favourites");
        }
    }
}
