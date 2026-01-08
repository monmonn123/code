package com.example.doan_mau;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ManagerActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        bottomNavigationView = findViewById(R.id.adminBottomNavigationView);

        if (savedInstanceState == null) {
            loadFragment(new ManagerHomeFragment()); // Mặc định vào trang chủ Manager
            bottomNavigationView.setSelectedItemId(R.id.nav_admin_home);
        }

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_admin_home) {
                loadFragment(new ManagerHomeFragment());
                return true;
            } else if (itemId == R.id.nav_admin_qa) {
                loadFragment(new SupportFragment());
                return true;
            } else if (itemId == R.id.nav_admin_notifications) {
                loadFragment(new NotificationFragment());
                return true;
            } else if (itemId == R.id.nav_admin_profile) {
                loadFragment(new ManagerProfileFragment());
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