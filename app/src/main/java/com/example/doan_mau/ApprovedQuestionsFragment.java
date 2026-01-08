package com.example.doan_mau;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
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
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ApprovedQuestionsFragment extends Fragment {

    private RecyclerView rvAdminList;
    private TextView tvEmpty;
    private BlogAdapter adapter;
    private List<BlogPost> approvedList = new ArrayList<>();
    private BlogApi api;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_list, container, false);
        
        rvAdminList = view.findViewById(R.id.rvAdminList);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        
        setupApi();
        setupRecyclerView();
        loadApprovedQuestions();
        
        return view;
    }

    private void setupApi() {
        if (getActivity() == null) return;
        SharedPreferences prefs = getActivity().getSharedPreferences("MY_APP_PREFS", Context.MODE_PRIVATE);
        String token = prefs.getString("TOKEN", "");
        api = RetrofitClient.getApiWithToken(token);
    }

    private void setupRecyclerView() {
        adapter = new BlogAdapter(approvedList, false);
        rvAdminList.setLayoutManager(new LinearLayoutManager(getContext()));
        rvAdminList.setAdapter(adapter);
    }

    private void loadApprovedQuestions() {
        if (api == null) setupApi();
        
        api.getPublicPosts().enqueue(new Callback<List<BlogPost>>() {
            @Override
            public void onResponse(Call<List<BlogPost>> call, Response<List<BlogPost>> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null) {
                    approvedList.clear();
                    approvedList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    tvEmpty.setVisibility(approvedList.isEmpty() ? View.VISIBLE : View.GONE);
                }
            }

            @Override
            public void onFailure(Call<List<BlogPost>> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), "Lỗi kết nối", Toast.LENGTH_SHORT).show();
            }
        });
    }
}