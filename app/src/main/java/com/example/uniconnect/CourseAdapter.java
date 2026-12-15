package com.example.uniconnect;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.VH> {

    public interface Listener {
        void onCourseClick(Course course);
        void onPopupAction(Course course, int menuItemId);
    }

    private final List<Course> shown = new ArrayList<>();
    private final Listener listener;
    private Course contextCourse;

    public CourseAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<Course> items) {
        shown.clear();
        if (items != null) {
            shown.addAll(items);
        }
        notifyDataSetChanged();
    }

    public Course getContextCourse() {
        return contextCourse;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_course, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Course c = shown.get(position);
        String prefix = (c.code != null && c.code.length() >= 2) ? c.code.substring(0, 2) : "UN";
        h.tvBadge.setText(prefix);
        h.tvTitle.setText(c.title);
        h.tvMeta.setText(c.code + " • " + c.credits + " Cr. Hrs");
        h.tvInstructor.setText(c.instructor);
        h.ivFav.setVisibility(c.favourite ? View.VISIBLE : View.GONE);

        // Click -> details
        h.itemView.setOnClickListener(v -> listener.onCourseClick(c));

        // Long press -> remember item, then the fragment's context menu opens
        h.itemView.setOnLongClickListener(v -> {
            contextCourse = c;
            return false; // false -> continue to showContextMenu()
        });

        // Three-dot button -> popup menu
        h.btnMore.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(v.getContext(), v);
            popup.inflate(R.menu.menu_course_popup);
            popup.getMenu().findItem(R.id.pop_favourite).setTitle(
                    c.favourite ? R.string.pop_unfavourite : R.string.pop_favourite);
            popup.setOnMenuItemClickListener(item -> {
                listener.onPopupAction(c, item.getItemId());
                return true;
            });
            popup.show();
        });
    }

    @Override
    public int getItemCount() {
        return shown.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvBadge, tvTitle, tvMeta, tvInstructor;
        ImageView ivFav;
        ImageButton btnMore;

        VH(@NonNull View itemView) {
            super(itemView);
            tvBadge = itemView.findViewById(R.id.tvBadge);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvMeta = itemView.findViewById(R.id.tvMeta);
            tvInstructor = itemView.findViewById(R.id.tvInstructor);
            ivFav = itemView.findViewById(R.id.ivFav);
            btnMore = itemView.findViewById(R.id.btnMore);
        }
    }
}