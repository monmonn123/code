package com.example.doan_mau;

import android.app.AlertDialog;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PendingQuestionsFragment extends Fragment {

    private RecyclerView rvAdminList;
    private TextView tvEmpty;
    private PendingQuestionAdapter adapter;
    private List<BlogPost> pendingList = new ArrayList<>();
    private BlogApi api;
    private String currentAdminId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_list, container, false);
        
        rvAdminList = view.findViewById(R.id.rvAdminList);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        
        setupApi();
        setupRecyclerView();
        loadPendingQuestions();
        
        return view;
    }

    private void setupApi() {
        SharedPreferences prefs = getActivity().getSharedPreferences("MY_APP_PREFS", Context.MODE_PRIVATE);
        String token = prefs.getString("TOKEN", "");
        currentAdminId = prefs.getString("USER_ID", "");
        api = RetrofitClient.getApiWithToken(token);
    }

    private void setupRecyclerView() {
        adapter = new PendingQuestionAdapter(pendingList, new PendingQuestionAdapter.OnActionClickListener() {
            @Override
            public void onApprove(String id) {
                updateQuestionStatus(id, "approved", "");
            }

            @Override
            public void onReject(String id) {
                showRejectDialog(id);
            }
        });
        rvAdminList.setLayoutManager(new LinearLayoutManager(getContext()));
        rvAdminList.setAdapter(adapter);
    }

    private void loadPendingQuestions() {
        api.getPendingPosts().enqueue(new Callback<List<BlogPost>>() {
            @Override
            public void onResponse(Call<List<BlogPost>> call, Response<List<BlogPost>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    pendingList.clear();
                    pendingList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    tvEmpty.setVisibility(pendingList.isEmpty() ? View.VISIBLE : View.GONE);
                }
            }
            @Override
            public void onFailure(Call<List<BlogPost>> call, Throwable t) {
                Toast.makeText(getContext(), "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateQuestionStatus(String id, String action, String message) {
        Map<String, String> body = new HashMap<>();
        body.put("action", action);
        body.put("message", message);
        body.put("adminId", currentAdminId); // GỬI ID NGƯỜI DUYỆT LÊN SERVER

        api.updateStatus(id, body).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), action.equals("approved") ? "Đã duyệt bài!" : "Đã từ chối bài!", Toast.LENGTH_SHORT).show();
                    loadPendingQuestions();
                }
            }
            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(getContext(), "Lỗi kết nối", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showRejectDialog(String id) {
        String[] reasons = {"Nội dung không phù hợp", "Spam", "Sai chủ đề"};
        boolean[] checkedItems = new boolean[reasons.length];
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Lý do từ chối");
        builder.setMultiChoiceItems(reasons, checkedItems, (dialog, which, isChecked) -> checkedItems[which] = isChecked);
        builder.setPositiveButton("Xác nhận", (dialog, which) -> {
            StringBuilder finalReason = new StringBuilder();
            for (int i = 0; i < reasons.length; i++) if (checkedItems[i]) finalReason.append(reasons[i]).append(" ");
            updateQuestionStatus(id, "rejected", finalReason.toString());
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }
}