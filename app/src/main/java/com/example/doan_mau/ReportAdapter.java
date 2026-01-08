package com.example.doan_mau;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.ReportViewHolder> {

    private List<ReportModel> reportList;

    public ReportAdapter(List<ReportModel> reportList) {
        this.reportList = reportList;
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_report_detail, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        ReportModel report = reportList.get(position);

        holder.tvType.setText(report.getTypeName().toUpperCase());
        
        // Hiển thị MSSV - Tên Người báo cáo
        if (report.reporterId != null) {
            holder.tvReporter.setText(report.reporterId.getDisplayName());
        } else {
            holder.tvReporter.setText("Không xác định");
        }

        // Hiển thị MSSV - Tên Đối tượng bị báo cáo
        if (report.reportedUserId != null) {
            holder.tvReportedUser.setText(report.reportedUserId.getDisplayName());
        } else {
            holder.tvReportedUser.setText("Không xác định");
        }

        holder.tvReason.setText("Lý do: " + report.reason);
        holder.tvDate.setText(report.getFormattedDate());
    }

    @Override
    public int getItemCount() {
        return reportList == null ? 0 : reportList.size();
    }

    static class ReportViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvReporter, tvReportedUser, tvReason, tvDate;

        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.tvReportType);
            tvReporter = itemView.findViewById(R.id.tvReporterInfo);
            tvReportedUser = itemView.findViewById(R.id.tvReportedUserInfo);
            tvReason = itemView.findViewById(R.id.tvReportReason);
            tvDate = itemView.findViewById(R.id.tvReportDate);
        }
    }
}