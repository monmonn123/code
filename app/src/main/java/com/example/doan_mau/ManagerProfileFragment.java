package com.example.doan_mau;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class ManagerProfileFragment extends Fragment {

    private TextView tvName, tvMssv, tvEmail, tvRole;
    private Button btnLogout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_manager_profile, container, false);

        tvName = view.findViewById(R.id.tvProfileName);
        tvMssv = view.findViewById(R.id.tvProfileMssv);
        tvEmail = view.findViewById(R.id.tvProfileEmail);
        tvRole = view.findViewById(R.id.tvProfileRole);
        btnLogout = view.findViewById(R.id.btnLogoutProfile);

        loadProfileData();

        btnLogout.setOnClickListener(v -> handleLogout());

        return view;
    }

    private void loadProfileData() {
        SharedPreferences prefs = getActivity().getSharedPreferences("MY_APP_PREFS", Context.MODE_PRIVATE);
        
        String fullName = prefs.getString("FULL_NAME", "Chưa cập nhật");
        String mssv = prefs.getString("USER_MSSV", "Chưa cập nhật");
        String email = prefs.getString("USER_EMAIL", "Chưa cập nhật");
        String role = prefs.getString("USER_ROLE", "Manager");

        tvName.setText(fullName);
        tvMssv.setText(mssv);
        tvEmail.setText(email);
        
        // Định dạng hiển thị Role
        if ("admin".equalsIgnoreCase(role)) {
            tvRole.setText("QUẢN TRỊ VIÊN");
        } else if ("manager".equalsIgnoreCase(role)) {
            tvRole.setText("QUẢN LÝ (MANAGER)");
        } else {
            tvRole.setText("SINH VIÊN");
        }
    }

    private void handleLogout() {
        SharedPreferences prefs = getActivity().getSharedPreferences("MY_APP_PREFS", Context.MODE_PRIVATE);
        prefs.edit().clear().apply();

        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        getActivity().finish();
        
        Toast.makeText(getContext(), "Đã đăng xuất", Toast.LENGTH_SHORT).show();
    }
}