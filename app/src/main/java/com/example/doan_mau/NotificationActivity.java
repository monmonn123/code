package com.example.doan_mau;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class NotificationActivity extends AppCompatActivity {

    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private String userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_notifications);

        tabLayout = findViewById(R.id.tabLayoutAdminNoti);
        viewPager = findViewById(R.id.viewPagerAdminNoti);

        SharedPreferences prefs = getSharedPreferences("MY_APP_PREFS", MODE_PRIVATE);
        userRole = prefs.getString("USER_ROLE", "user");

        setupViewPager();
    }

    private void setupViewPager() {
        // Kiểm tra nếu là ADMIN hoặc MANAGER
        boolean isStaff = "admin".equalsIgnoreCase(userRole) || "manager".equalsIgnoreCase(userRole);

        if (isStaff) {
            // Giao diện cho Quản lý (Admin/Manager): Hiện 3 tab
            if (tabLayout != null) tabLayout.setVisibility(View.VISIBLE);
            
            viewPager.setAdapter(new FragmentStateAdapter(this) {
                @NonNull
                @Override
                public Fragment createFragment(int position) {
                    switch (position) {
                        case 0: return new PendingQuestionsFragment();
                        case 1: return new ApprovedQuestionsFragment();
                        case 2: return new ReportsFragment();
                        default: return new Fragment();
                    }
                }

                @Override
                public int getItemCount() {
                    return 3;
                }
            });

            if (tabLayout != null) {
                new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
                    switch (position) {
                        case 0: tab.setText("Chờ duyệt"); break;
                        case 1: tab.setText("Đã duyệt"); break;
                        case 2: tab.setText("Báo cáo"); break;
                    }
                }).attach();
            }
        } else {
            // Giao diện cho User: Không có tab, chỉ hiện thông báo cá nhân
            if (tabLayout != null) tabLayout.setVisibility(View.GONE);
            
            viewPager.setAdapter(new FragmentStateAdapter(this) {
                @NonNull
                @Override
                public Fragment createFragment(int position) {
                    return new UserNotificationsFragment();
                }

                @Override
                public int getItemCount() {
                    return 1;
                }
            });
        }
    }
}