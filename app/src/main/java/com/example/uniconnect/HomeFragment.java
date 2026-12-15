package com.example.uniconnect;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.button.MaterialButton;

public class HomeFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_home, container, false);

        MaterialButton btnQuickCourses = v.findViewById(R.id.btnQuickCourses);
        MaterialButton btnQuickSchedule = v.findViewById(R.id.btnQuickSchedule);

        if (btnQuickCourses != null) {
            btnQuickCourses.setOnClickListener(view -> {
                if (requireActivity() instanceof DashboardActivity) {
                    ViewPager2 pager = requireActivity().findViewById(R.id.viewPager);
                    if (pager != null) pager.setCurrentItem(1, true);
                }
            });
        }

        if (btnQuickSchedule != null) {
            btnQuickSchedule.setOnClickListener(view -> {
                if (requireActivity() instanceof DashboardActivity) {
                    ViewPager2 pager = requireActivity().findViewById(R.id.viewPager);
                    if (pager != null) pager.setCurrentItem(2, true);
                }
            });
        }

        return v;
    }
}
