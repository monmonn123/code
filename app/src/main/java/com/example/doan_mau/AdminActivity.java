package com.example.doan_mau;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AdminActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        bottomNavigationView = findViewById(R.id.adminBottomNavigationView);

        // Lấy role của user để hiển thị Fragment tương ứng ở tab 4
        SharedPreferences prefs = getSharedPreferences("MY_APP_PREFS", MODE_PRIVATE);
        String userRole = prefs.getString("USER_ROLE", "");

        if (savedInstanceState == null) {
            loadFragment(new SupportFragment());
            bottomNavigationView.setSelectedItemId(R.id.nav_admin_qa);
        }

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_admin_home) {
                // AdminHomeFragment có thể thêm sau
                return true;
            } else if (itemId == R.id.nav_admin_qa) {
                loadFragment(new SupportFragment());
                return true;
            } else if (itemId == R.id.nav_admin_notifications) {
                loadFragment(new NotificationFragment());
                return true;
            } else if (itemId == R.id.nav_admin_profile) {
                // NẾU LÀ ADMIN THÌ HIỆN QUẢN LÝ USER, NẾU LÀ MANAGER THÌ HIỆN PROFILE CÁ NHÂN
                if ("admin".equalsIgnoreCase(userRole)) {
                    loadFragment(new AdminUserFragment());
                } else {
                    loadFragment(new ManagerProfileFragment());
                }
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.admin_fragment_container, fragment)
                .commit();
    }
}