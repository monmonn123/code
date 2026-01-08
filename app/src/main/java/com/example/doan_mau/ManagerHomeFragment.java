package com.example.doan_mau;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ManagerHomeFragment extends Fragment {

    private RecyclerView rvHistory;
    private PendingQuestionAdapter adapter; // Dùng lại adapter duyệt bài để hiển thị
    private List<BlogPost> historyList = new ArrayList<>();
    private BlogApi api;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_manager_home, container, false);
        rvHistory = view.findViewById(R.id.rvManagerHistory);
        
        setupRecyclerView();
        loadHistory();
        
        return view;
    }

    private void setupRecyclerView() {
        // Hiển thị ở chế độ xem lại (không có nút Duyệt/Từ chối)
        adapter = new PendingQuestionAdapter(historyList, null); 
        rvHistory.setLayoutManager(new LinearLayoutManager(getContext()));
        rvHistory.setAdapter(adapter);
    }

    private void loadHistory() {
        SharedPreferences prefs = getActivity().getSharedPreferences("MY_APP_PREFS", Context.MODE_PRIVATE);
        String adminId = prefs.getString("USER_ID", "");
        String token = prefs.getString("TOKEN", "");

        api = RetrofitClient.getApiWithToken(token);
        
        // Cần thêm endpoint này vào BlogApi.java
        api.getManagerHistory(adminId).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Map<String, Object>> rawList = (List<Map<String, Object>>) response.body().get("history");
                    historyList.clear();
                    if (rawList != null) {
                        com.google.gson.Gson gson = new com.google.gson.Gson();
                        for (Map<String, Object> map : rawList) {
                            String json = gson.toJson(map);
                            historyList.add(gson.fromJson(json, BlogPost.class));
                        }
                    }
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(getContext(), "Lỗi tải lịch sử", Toast.LENGTH_SHORT).show();
            }
        });
    }
}