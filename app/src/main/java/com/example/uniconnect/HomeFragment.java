package com.example.uniconnect;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class HomeFragment extends Fragment {

    private TextView tvAnnouncementsFeed;
    private ProgressBar pbAnnounce;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_home, container, false);

        MaterialButton btnQuickCourses = v.findViewById(R.id.btnQuickCourses);
        MaterialButton btnQuickSchedule = v.findViewById(R.id.btnQuickSchedule);
        MaterialButton btnQuickBrowser = v.findViewById(R.id.btnQuickBrowser);
        MaterialButton btnQuickMap = v.findViewById(R.id.btnQuickMap);
        MaterialButton btnQuickAiOcr = v.findViewById(R.id.btnQuickAiOcr);
        MaterialButton btnQuickSync = v.findViewById(R.id.btnQuickSync);
        MaterialButton btnQuickAlert = v.findViewById(R.id.btnQuickAlert);

        tvAnnouncementsFeed = v.findViewById(R.id.tvAnnouncementsFeed);
        pbAnnounce = v.findViewById(R.id.pbAnnounce);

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

        if (btnQuickBrowser != null) {
            btnQuickBrowser.setOnClickListener(view ->
                    startActivity(new Intent(requireContext(), MiniBrowserActivity.class)));
        }

        if (btnQuickMap != null) {
            btnQuickMap.setOnClickListener(view ->
                    startActivity(new Intent(requireContext(), CampusMapActivity.class)));
        }

        if (btnQuickAiOcr != null) {
            btnQuickAiOcr.setOnClickListener(view ->
                    startActivity(new Intent(requireContext(), AiOcrActivity.class)));
        }

        if (btnQuickSync != null) {
            btnQuickSync.setOnClickListener(view -> {
                Toast.makeText(requireContext(), "Starting cloud sync...", Toast.LENGTH_SHORT).show();
                new SyncManager(requireContext()).startSync(new SyncManager.SyncCallback() {
                    @Override
                    public void onSyncStarted() {
                    }

                    @Override
                    public void onSyncSuccess(String message) {
                        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onSyncError(String error) {
                        Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
                    }
                });
            });
        }

        if (btnQuickAlert != null) {
            btnQuickAlert.setOnClickListener(view -> {
                NotificationHelper.showNotification(
                        requireContext(),
                        "UniConnect Instant Alert",
                        "Campus notification broadcast practice trigger!"
                );
                Intent broadcast = new Intent(UniBroadcastReceiver.ACTION_ALERT);
                broadcast.setPackage(requireContext().getPackageName());
                broadcast.putExtra(UniBroadcastReceiver.EXTRA_MESSAGE, "Instant notification broadcast emitted.");
                requireContext().sendBroadcast(broadcast);
            });
        }

        loadWebServicesAnnouncements();

        return v;
    }

    private void loadWebServicesAnnouncements() {
        if (pbAnnounce != null) pbAnnounce.setVisibility(View.VISIBLE);
        WebServiceClient client = new WebServiceClient(requireContext());
        client.fetchRemoteAnnouncements(new WebServiceClient.ApiCallback<List<String>>() {
            @Override
            public void onSuccess(List<String> announcements) {
                if (pbAnnounce != null) pbAnnounce.setVisibility(View.GONE);
                if (tvAnnouncementsFeed != null) {
                    StringBuilder sb = new StringBuilder();
                    for (String item : announcements) {
                        sb.append(item).append("\n\n");
                    }
                    tvAnnouncementsFeed.setText(sb.toString().trim());
                }
            }

            @Override
            public void onError(String error) {
                if (pbAnnounce != null) pbAnnounce.setVisibility(View.GONE);
                if (tvAnnouncementsFeed != null) {
                    tvAnnouncementsFeed.setText("Failed to load announcements: " + error);
                }
            }
        });
    }
}
