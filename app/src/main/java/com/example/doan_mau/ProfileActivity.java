package com.example.doan_mau;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import de.hdodenhof.circleimageview.CircleImageView;

public class ProfileActivity extends AppCompatActivity {

    private CircleImageView imgProfileAvatar;
    private TextView tvFullName, tvMssv, tvEmail, tvRole;
    private Button btnLogout, btnEditProfile;

    private final ActivityResultLauncher<Intent> editProfileLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    loadUserData(); // Tải lại dữ liệu sau khi chỉnh sửa thành công
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        imgProfileAvatar = findViewById(R.id.imgProfileAvatar);
        tvFullName = findViewById(R.id.tvProfileFullName);
        tvMssv = findViewById(R.id.tvProfileMssv);
        tvEmail = findViewById(R.id.tvProfileEmail);
        tvRole = findViewById(R.id.tvProfileRole);
        btnLogout = findViewById(R.id.btnLogout);
        btnEditProfile = findViewById(R.id.btnEditProfile);

        loadUserData();

        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditProfileActivity.class);
            editProfileLauncher.launch(intent);
        });

        btnLogout.setOnClickListener(v -> logout());
    }

    private void loadUserData() {
        SharedPreferences prefs = getSharedPreferences("MY_APP_PREFS", MODE_PRIVATE);
        
        String name = prefs.getString("FULL_NAME", "Chưa có tên");
        String mssv = prefs.getString("USER_MSSV", "Chưa có MSSV");
        String email = prefs.getString("USER_EMAIL", "sinhvien@hcmute.edu.vn");
        String role = prefs.getString("USER_ROLE", "user");
        String avatar = prefs.getString("USER_AVATAR", "");

        tvFullName.setText(name);
        tvMssv.setText(mssv);
        tvEmail.setText(email);
        
        // Hiển thị Avatar sử dụng Glide
        if (avatar != null && !avatar.isEmpty()) {
            String fullUrl = RetrofitClient.BASE_URL + avatar.replace("\\", "/");
            Glide.with(this)
                 .load(fullUrl)
                 .placeholder(R.drawable.ic_person)
                 .error(R.drawable.ic_person)
                 .into(imgProfileAvatar);
        } else {
            imgProfileAvatar.setImageResource(R.drawable.ic_person);
        }

        if ("user".equalsIgnoreCase(role)) {
            tvRole.setText("SINH VIÊN (USER)");
        } else {
            tvRole.setText(role.toUpperCase());
        }
    }

    private void logout() {
        SharedPreferences prefs = getSharedPreferences("MY_APP_PREFS", MODE_PRIVATE);
        prefs.edit().clear().apply(); 
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
        Toast.makeText(this, "Đã đăng xuất", Toast.LENGTH_SHORT).show();
    }
}