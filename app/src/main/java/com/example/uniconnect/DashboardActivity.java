package com.example.uniconnect;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class DashboardActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private static final String[] TAB_TITLES = {"Home", "Courses", "Schedule"};
    private static final int[] TAB_ICONS = {
            android.R.drawable.ic_menu_compass,
            android.R.drawable.ic_menu_agenda,
            android.R.drawable.ic_menu_recent_history
    };
    private static final int[] NAV_IDS = {
            R.id.nav_dashboard,
            R.id.nav_courses,
            R.id.nav_schedule
    };

    private DrawerLayout drawer;
    private NavigationView navView;
    private ViewPager2 pager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        NotificationHelper.requestNotificationPermissionIfNeeded(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawer = findViewById(R.id.drawerLayout);
        navView = findViewById(R.id.navView);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.drawer_open, R.string.drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();
        navView.setNavigationItemSelectedListener(this);

        View header = navView.getHeaderView(0);
        if (header != null) {
            PreferencesManager prefs = new PreferencesManager(this);
            ((TextView) header.findViewById(R.id.tvNavName)).setText(prefs.getUserName());
            ((TextView) header.findViewById(R.id.tvNavEmail)).setText(prefs.getUserEmail());
        }

        pager = findViewById(R.id.viewPager);
        pager.setAdapter(new MainPagerAdapter(this));
        pager.setOffscreenPageLimit(2);

        TabLayout tabs = findViewById(R.id.tabLayout);
        new TabLayoutMediator(tabs, pager, (tab, pos) -> {
            tab.setText(TAB_TITLES[pos]);
            tab.setIcon(TAB_ICONS[pos]);
        }).attach();

        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                if (position < NAV_IDS.length) {
                    navView.setCheckedItem(NAV_IDS[position]);
                }
            }
        });
    }

    private CoursesFragment getCoursesFragment() {
        Fragment f = getSupportFragmentManager().findFragmentByTag("f1");
        return (f instanceof CoursesFragment) ? (CoursesFragment) f : null;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard_options, menu);
        MenuItem searchItem = menu.findItem(R.id.action_search);
        if (searchItem != null && searchItem.getActionView() instanceof SearchView) {
            SearchView sv = (SearchView) searchItem.getActionView();
            sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    CoursesFragment cf = getCoursesFragment();
                    if (cf != null) cf.filterCourses(query);
                    return true;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    CoursesFragment cf = getCoursesFragment();
                    if (cf != null) cf.filterCourses(newText);
                    return true;
                }
            });
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        CoursesFragment cf = getCoursesFragment();
        if (id == R.id.action_browser) {
            startActivity(new Intent(this, MiniBrowserActivity.class));
            return true;
        } else if (id == R.id.action_map) {
            startActivity(new Intent(this, CampusMapActivity.class));
            return true;
        } else if (id == R.id.action_ai_ocr) {
            startActivity(new Intent(this, AiOcrActivity.class));
            return true;
        } else if (id == R.id.action_sync) {
            performSync();
            return true;
        } else if (id == R.id.action_alert) {
            triggerNotificationAlert();
            return true;
        } else if (id == R.id.action_add_course) {
            CourseDbHelper db = new CourseDbHelper(this);
            db.insert(new Course("AI-3401", "Computer Vision", "Dr. Sara Ahmed", 3, false));
            pager.setCurrentItem(1, true);
            if (cf != null) cf.reloadCourses();
            Toast.makeText(this, "Sample course added to SQLite", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_refresh) {
            if (cf != null) cf.reloadCourses();
            Toast.makeText(this, "Refreshed", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_sort_az) {
            pager.setCurrentItem(1, true);
            if (cf != null) cf.toggleSortAz();
            return true;
        } else if (id == R.id.action_profile) {
            Toast.makeText(this, "Profile: Admin User", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_about) {
            Toast.makeText(this, "UniConnect LMS Portal v4.0", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_logout) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_dashboard) {
            pager.setCurrentItem(0, true);
        } else if (id == R.id.nav_courses) {
            pager.setCurrentItem(1, true);
        } else if (id == R.id.nav_schedule) {
            pager.setCurrentItem(2, true);
        } else if (id == R.id.nav_browser) {
            startActivity(new Intent(this, MiniBrowserActivity.class));
        } else if (id == R.id.nav_map) {
            startActivity(new Intent(this, CampusMapActivity.class));
        } else if (id == R.id.nav_ai_ocr) {
            startActivity(new Intent(this, AiOcrActivity.class));
        } else if (id == R.id.nav_sync) {
            performSync();
        } else if (id == R.id.nav_alert) {
            triggerNotificationAlert();
        } else if (id == R.id.nav_profile) {
            Toast.makeText(this, "Profile: Admin User", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_about) {
            Toast.makeText(this, "UniConnect LMS Portal v4.0", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_logout) {
            finish();
        }
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }

    private void performSync() {
        Toast.makeText(this, "Syncing data with cloud...", Toast.LENGTH_SHORT).show();
        new SyncManager(this).startSync(new SyncManager.SyncCallback() {
            @Override
            public void onSyncStarted() {
            }

            @Override
            public void onSyncSuccess(String message) {
                Toast.makeText(DashboardActivity.this, message, Toast.LENGTH_SHORT).show();
                CoursesFragment cf = getCoursesFragment();
                if (cf != null) cf.reloadCourses();
            }

            @Override
            public void onSyncError(String error) {
                Toast.makeText(DashboardActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void triggerNotificationAlert() {
        NotificationHelper.showNotification(
                this,
                "UniConnect Campus Broadcast",
                "Instant status bar alert notification practice broadcast!"
        );
        Intent broadcast = new Intent(UniBroadcastReceiver.ACTION_ALERT);
        broadcast.setPackage(getPackageName());
        broadcast.putExtra(UniBroadcastReceiver.EXTRA_MESSAGE, "Instant notification broadcast emitted from dashboard.");
        sendBroadcast(broadcast);
    }
}
