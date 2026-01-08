package com.example.doan_mau;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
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

public class ReportsFragment extends Fragment {

    private RecyclerView rvReports;
    private TextView tvEmpty;
    private ReportAdapter adapter;
    private List<ReportModel> reportList = new ArrayList<>();
    private BlogApi api;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_list, container, false);
        
        rvReports = view.findViewById(R.id.rvAdminList);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        
        setupApi();
        setupRecyclerView();
        loadReports();
        
        return view;
    }

    private void setupApi() {
        if (getActivity() == null) return;
        SharedPreferences prefs = getActivity().getSharedPreferences("MY_APP_PREFS", Context.MODE_PRIVATE);
        String token = prefs.getString("TOKEN", "");
        api = RetrofitClient.getApiWithToken(token);
    }

    private void setupRecyclerView() {
        adapter = new ReportAdapter(reportList);
        rvReports.setLayoutManager(new LinearLayoutManager(getContext()));
        rvReports.setAdapter(adapter);
    }

    private void loadReports() {
        if (api == null) setupApi();

        api.getAllReportedPosts().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (!isAdded()) return;
                
                if (response.isSuccessful() && response.body() != null) {
                    List<Map<String, Object>> rawList = (List<Map<String, Object>>) response.body().get("reports");
                    reportList.clear();
                    if (rawList != null) {
                        com.google.gson.Gson gson = new com.google.gson.Gson();
                        for (Map<String, Object> map : rawList) {
                            String json = gson.toJson(map);
                            reportList.add(gson.fromJson(json, ReportModel.class));
                        }
                    }
                    adapter.notifyDataSetChanged();
                    tvEmpty.setVisibility(reportList.isEmpty() ? View.VISIBLE : View.GONE);
                    if (reportList.isEmpty()) tvEmpty.setText("Hiện tại không có báo cáo nào");
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), "Lỗi kết nối server", Toast.LENGTH_SHORT).show();
            }
        });
    }
}