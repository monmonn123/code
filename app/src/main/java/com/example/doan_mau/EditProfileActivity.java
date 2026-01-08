package com.example.doan_mau;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import de.hdodenhof.circleimageview.CircleImageView;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Map;

public class EditProfileActivity extends AppCompatActivity {

    private CircleImageView imgEditAvatar;
    private TextInputEditText etFullName, etMssv;
    private Button btnSave;
    private Uri selectedImageUri;
    private String userId, token, currentEmail;

    private final ActivityResultLauncher<Intent> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    imgEditAvatar.setImageURI(selectedImageUri);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        imgEditAvatar = findViewById(R.id.imgEditAvatar);
        etFullName = findViewById(R.id.etEditFullName);
        etMssv = findViewById(R.id.etEditMssv);
        btnSave = findViewById(R.id.btnSaveProfile);

        SharedPreferences prefs = getSharedPreferences("MY_APP_PREFS", MODE_PRIVATE);
        userId = prefs.getString("USER_ID", "");
        token = prefs.getString("TOKEN", "");
        currentEmail = prefs.getString("USER_EMAIL", "");
        
        etFullName.setText(prefs.getString("FULL_NAME", ""));
        etMssv.setText(prefs.getString("USER_MSSV", ""));

        imgEditAvatar.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            pickImageLauncher.launch(intent);
        });

        btnSave.setOnClickListener(v -> saveProfile());
    }

    private void saveProfile() {
        String newName = etFullName.getText().toString().trim();
        String newMssv = etMssv.getText().toString().trim();

        if (newName.isEmpty() || newMssv.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        RequestBody namePart = RequestBody.create(MediaType.parse("text/plain"), newName);
        RequestBody mssvPart = RequestBody.create(MediaType.parse("text/plain"), newMssv);
        RequestBody emailPart = RequestBody.create(MediaType.parse("text/plain"), currentEmail);

        MultipartBody.Part avatarPart = null;
        if (selectedImageUri != null) {
            File file = uriToFile(selectedImageUri);
            if (file != null) {
                RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
                avatarPart = MultipartBody.Part.createFormData("avatar", file.getName(), requestFile);
            }
        }

        // Đảm bảo Token được gửi đúng định dạng "Bearer [token]"
        BlogApi api = RetrofitClient.getApiWithToken(token);
        api.updateProfile(userId, namePart, emailPart, mssvPart, avatarPart).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> userData = (Map<String, Object>) response.body().get("user");
                    
                    SharedPreferences.Editor editor = getSharedPreferences("MY_APP_PREFS", MODE_PRIVATE).edit();
                    editor.putString("FULL_NAME", (String) userData.get("hoTen"));
                    editor.putString("USER_MSSV", (String) userData.get("mssv"));
                    
                    if (userData.containsKey("avatar")) {
                        editor.putString("USER_AVATAR", (String) userData.get("avatar"));
                    }
                    
                    editor.apply();

                    Toast.makeText(EditProfileActivity.this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    String errorMsg = "Lỗi " + response.code();
                    if (response.code() == 403) errorMsg = "Phiên đăng nhập hết hạn!";
                    Toast.makeText(EditProfileActivity.this, "Lỗi server: " + errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(EditProfileActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private File uriToFile(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            File tempFile = new File(getCacheDir(), "avatar_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream outputStream = new FileOutputStream(tempFile);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.close();
            inputStream.close();
            return tempFile;
        } catch (Exception e) {
            Log.e("EditProfile", "File error: " + e.getMessage());
            return null;
        }
    }
}