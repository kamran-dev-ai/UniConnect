package com.example.uniconnect;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class CoursesFragment extends Fragment implements CourseAdapter.Listener {

    private CourseDbHelper dbHelper;
    private CourseAdapter adapter;
    private TextView tvCourseCount;
    private List<Course> allCourses = new ArrayList<>();
    private boolean sortAz = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_courses, container, false);
        tvCourseCount = v.findViewById(R.id.tvCourseCount);
        RecyclerView rv = v.findViewById(R.id.rvCourses);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));

        dbHelper = new CourseDbHelper(requireContext());
        adapter = new CourseAdapter(this);
        rv.setAdapter(adapter);
        registerForContextMenu(rv);

        reloadCourses();
        return v;
    }

    public void reloadCourses() {
        allCourses = dbHelper.getAll(sortAz);
        adapter.setItems(allCourses);
        tvCourseCount.setText(allCourses.size() + " courses • source: SQLite");
    }

    public void toggleSortAz() {
        sortAz = !sortAz;
        reloadCourses();
    }

    public void filterCourses(String query) {
        if (query == null || query.trim().isEmpty()) {
            adapter.setItems(allCourses);
            return;
        }
        String q = query.toLowerCase().trim();
        List<Course> filtered = new ArrayList<>();
        for (Course c : allCourses) {
            if (c.title.toLowerCase().contains(q)
                    || c.code.toLowerCase().contains(q)
                    || c.instructor.toLowerCase().contains(q)) {
                filtered.add(c);
            }
        }
        adapter.setItems(filtered);
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v,
                                    @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        MenuInflater inflater = requireActivity().getMenuInflater();
        inflater.inflate(R.menu.menu_course_context, menu);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        Course target = adapter.getContextCourse();
        if (target == null) return super.onContextItemSelected(item);

        int id = item.getItemId();
        if (id == R.id.ctx_edit) {
            target.title = target.title + " (Updated)";
            dbHelper.update(target);
            reloadCourses();
            Toast.makeText(requireContext(), "Course updated", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.ctx_delete) {
            dbHelper.delete(target.id);
            reloadCourses();
            Toast.makeText(requireContext(), "Course deleted", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onContextItemSelected(item);
    }

    @Override
    public void onCourseClick(Course course) {
        android.content.Intent intent = new android.content.Intent(requireContext(), CourseDetailActivity.class);
        intent.putExtra(CourseDetailActivity.EXTRA_COURSE, course);
        startActivity(intent);
    }

    @Override
    public void onPopupAction(Course course, int menuItemId) {
        if (menuItemId == R.id.pop_details) {
            onCourseClick(course);
        } else if (menuItemId == R.id.pop_favourite) {
            course.favourite = !course.favourite;
            dbHelper.update(course);
            reloadCourses();
        } else if (menuItemId == R.id.pop_share) {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT, course.code + " - " + course.title);
            startActivity(Intent.createChooser(share, "Share Course"));
        }
    }
}