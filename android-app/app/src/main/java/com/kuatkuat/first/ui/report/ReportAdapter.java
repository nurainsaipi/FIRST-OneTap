package com.kuatkuat.first.ui.report;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.kuatkuat.first.R;
import com.kuatkuat.first.data.model.Report;
import com.kuatkuat.first.utils.StatusMapper;
import com.kuatkuat.first.utils.TimeUtils;

import java.util.ArrayList;
import java.util.List;

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.ReportViewHolder> {

    private final Context context;
    private final List<Report> reportList = new ArrayList<>();

    public ReportAdapter(Context context) {
        this.context = context;
    }

    public void setReports(List<Report> newReports) {
        reportList.clear();
        if (newReports != null) {
            reportList.addAll(newReports);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_report_card, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        Report report = reportList.get(position);
        holder.bind(report);
    }

    @Override
    public int getItemCount() {
        return reportList.size();
    }

    class ReportViewHolder extends RecyclerView.ViewHolder {
        private final View viewLeftStripe;
        private final TextView tvCodePriority;
        private final TextView tvStatusPill;
        private final TextView tvTitle;
        private final TextView tvLocation;
        private final TextView tvTime;
        private final View layoutInfoBox;
        private final ImageView imgInfoIcon;
        private final TextView tvInfoNote;
        private final TextView tvFooterText;
        private final TextView btnAction;

        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            viewLeftStripe = itemView.findViewById(R.id.viewReportLeftStripe);
            tvCodePriority = itemView.findViewById(R.id.tvReportCodePriority);
            tvStatusPill = itemView.findViewById(R.id.tvReportStatusPill);
            tvTitle = itemView.findViewById(R.id.tvReportTitle);
            tvLocation = itemView.findViewById(R.id.tvReportLocation);
            tvTime = itemView.findViewById(R.id.tvReportTime);
            layoutInfoBox = itemView.findViewById(R.id.layoutReportInfoBox);
            imgInfoIcon = itemView.findViewById(R.id.imgReportInfoIcon);
            tvInfoNote = itemView.findViewById(R.id.tvReportInfoNote);
            tvFooterText = itemView.findViewById(R.id.tvReportFooterText);
            btnAction = itemView.findViewById(R.id.btnReportAction);
        }

        public void bind(Report report) {
            StatusMapper.StatusInfo statusInfo = StatusMapper.map(context, report.getStatus());

            // Left stripe color
            viewLeftStripe.setBackgroundColor(statusInfo.leftStripeColor);

            // Code & priority or custom label
            String priorityText = "Priority " + report.getPriority();
            if ("rejected".equalsIgnoreCase(report.getStatus())) {
                priorityText = "Dismissed";
            } else if ("under_verification".equalsIgnoreCase(report.getStatus())) {
                priorityText = "Triage Pending";
            }
            tvCodePriority.setText("#" + report.getReportCode() + " • " + priorityText);

            // Status Pill
            tvStatusPill.setText(statusInfo.displayLabel);
            tvStatusPill.setTextColor(statusInfo.pillTextColor);
            GradientDrawable pillDrawable = new GradientDrawable();
            pillDrawable.setShape(GradientDrawable.RECTANGLE);
            pillDrawable.setCornerRadius(18);
            pillDrawable.setColor(statusInfo.pillBgColor);
            tvStatusPill.setBackground(pillDrawable);

            // Title, location, time
            tvTitle.setText(report.getTitle());
            tvLocation.setText(report.getLocationText());
            tvTime.setText(TimeUtils.formatReportTime(report.getCreatedAt()));

            // Info Box content
            if (report.getRejectionReason() != null && !report.getRejectionReason().isEmpty()) {
                layoutInfoBox.setVisibility(View.VISIBLE);
                layoutInfoBox.setBackgroundResource(R.drawable.bg_info_box_red);
                imgInfoIcon.setImageResource(R.drawable.ic_crime_report);
                imgInfoIcon.setColorFilter(Color.parseColor("#DC2626"));
                tvInfoNote.setText("Reason: " + report.getRejectionReason());
            } else if (report.getInfoNote() != null && !report.getInfoNote().isEmpty()) {
                layoutInfoBox.setVisibility(View.VISIBLE);
                if ("resolved".equalsIgnoreCase(report.getStatus())) {
                    layoutInfoBox.setBackgroundResource(R.drawable.bg_info_box_green);
                    imgInfoIcon.setImageResource(R.drawable.ic_security_check);
                    imgInfoIcon.setColorFilter(Color.parseColor("#16A34A"));
                } else if ("medical".equalsIgnoreCase(report.getCategory())) {
                    layoutInfoBox.setBackgroundResource(R.drawable.bg_info_box_blue);
                    imgInfoIcon.setImageResource(R.drawable.ic_medical_kit);
                    imgInfoIcon.setColorFilter(Color.parseColor("#2563EB"));
                } else {
                    layoutInfoBox.setBackgroundResource(R.drawable.bg_info_box_blue);
                    imgInfoIcon.setImageResource(R.drawable.ic_ambulance);
                    imgInfoIcon.setColorFilter(Color.parseColor("#2563EB"));
                }
                tvInfoNote.setText(report.getInfoNote());
            } else {
                layoutInfoBox.setVisibility(View.GONE);
            }

            // Footer Text
            if (report.getDurationMinutes() != null) {
                tvFooterText.setText("Duration: " + report.getDurationMinutes() + "m");
            } else if (report.getCitizenAlertCount() != null) {
                tvFooterText.setText(report.getCitizenAlertCount() + " citizen alerts");
            } else if ("rejected".equalsIgnoreCase(report.getStatus())) {
                tvFooterText.setText("Acoustic Log #882");
            } else if ("medical".equalsIgnoreCase(report.getCategory())) {
                tvFooterText.setText("Vitals stabilizing");
            } else {
                tvFooterText.setText("Real-time telemetry active");
            }

            // Button styling & action
            btnAction.setText(statusInfo.actionButtonLabel);
            if ("assistance_dispatched".equalsIgnoreCase(report.getStatus())) {
                btnAction.setBackgroundResource(R.drawable.bg_btn_primary);
                btnAction.setTextColor(Color.WHITE);
            } else if ("in_progress".equalsIgnoreCase(report.getStatus()) || "under_verification".equalsIgnoreCase(report.getStatus())) {
                btnAction.setBackgroundResource(R.drawable.bg_btn_secondary);
                btnAction.setTextColor(ContextCompat.getColor(context, R.color.primary_blue));
            } else {
                btnAction.setBackgroundResource(R.drawable.bg_chip_unselected);
                btnAction.setTextColor(ContextCompat.getColor(context, R.color.text_primary));
            }

            btnAction.setOnClickListener(v -> handleReportAction(report));
            itemView.setOnClickListener(v -> showReportDetailsDialog(report));
        }

        private void handleReportAction(Report report) {
            boolean isInitialSample = com.kuatkuat.first.utils.AppConfig.USE_SAMPLE_DATA && 
                    (report.getId() != null && report.getId().startsWith("sample-rep-"));

            if (!isInitialSample) {
                Intent intent = new Intent(context, com.kuatkuat.first.ui.tracking.ReportTrackingActivity.class);
                intent.putExtra(com.kuatkuat.first.ui.tracking.ReportTrackingActivity.EXTRA_REPORT_ID, 
                        report.getId() != null ? report.getId() : report.getReportCode());
                context.startActivity(intent);
                return;
            }

            String status = report.getStatus() != null ? report.getStatus().toLowerCase() : "";
            if ("assistance_dispatched".equals(status)) {
                new AlertDialog.Builder(context)
                        .setTitle("Live Unit Telemetry")
                        .setMessage("Report #" + report.getReportCode() + " has dispatched response units (" + 
                                (report.getAssignedUnitText() != null ? report.getAssignedUnitText() : "Paramedic Unit 12") + 
                                ").\n\nLive GPS map tracking stream will be connected in Phase 3.")
                        .setPositiveButton("OK", null)
                        .show();
            } else {
                showReportDetailsDialog(report);
            }
        }

        private void showReportDetailsDialog(Report report) {
            StringBuilder sb = new StringBuilder();
            sb.append("Report Code: #").append(report.getReportCode()).append("\n");
            sb.append("Status: ").append(StatusMapper.map(context, report.getStatus()).displayLabel).append("\n");
            sb.append("Priority: Level ").append(report.getPriority()).append("\n");
            sb.append("Category: ").append(report.getCategory()).append("\n");
            sb.append("Location: ").append(report.getLocationText()).append("\n");
            sb.append("Reported: ").append(TimeUtils.formatReportTime(report.getCreatedAt())).append("\n");

            if (report.getAssignedUnitText() != null) {
                sb.append("Assigned Unit: ").append(report.getAssignedUnitText()).append("\n");
            }
            if (report.getInfoNote() != null) {
                sb.append("Notes: ").append(report.getInfoNote()).append("\n");
            }
            if (report.getRejectionReason() != null) {
                sb.append("Audit Reason: ").append(report.getRejectionReason()).append("\n");
            }

            new AlertDialog.Builder(context)
                    .setTitle(report.getTitle())
                    .setMessage(sb.toString())
                    .setPositiveButton("Close", null)
                    .show();
        }
    }
}
