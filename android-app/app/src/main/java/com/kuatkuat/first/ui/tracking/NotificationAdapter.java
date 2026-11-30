package com.kuatkuat.first.ui.tracking;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.kuatkuat.first.R;
import com.kuatkuat.first.data.model.AppNotification;
import com.kuatkuat.first.utils.TimeUtils;

import java.util.ArrayList;
import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_HEADER = 0;
    private static final int VIEW_TYPE_CARD = 1;

    public interface NotificationActionListener {
        void onMarkAsRead(AppNotification notification);
        void onDismiss(AppNotification notification);
    }

    public static class TimelineItem {
        public final boolean isHeader;
        public final String headerTitle;
        public final String headerSubtitle;
        public final AppNotification notification;

        public TimelineItem(String headerTitle, String headerSubtitle) {
            this.isHeader = true;
            this.headerTitle = headerTitle;
            this.headerSubtitle = headerSubtitle;
            this.notification = null;
        }

        public TimelineItem(AppNotification notification) {
            this.isHeader = false;
            this.headerTitle = null;
            this.headerSubtitle = null;
            this.notification = notification;
        }
    }

    private final Context context;
    private final NotificationActionListener listener;
    private final List<TimelineItem> items = new ArrayList<>();

    public NotificationAdapter(Context context, NotificationActionListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setNotifications(List<AppNotification> rawNotifications) {
        items.clear();
        if (rawNotifications != null && !rawNotifications.isEmpty()) {
            String lastGroup = "";
            for (AppNotification notif : rawNotifications) {
                String group = TimeUtils.getDayGroup(notif.getCreatedAt());
                if (!group.equals(lastGroup)) {
                    String sub = "TODAY".equals(group) ? "Real-time sync" : "Archived";
                    items.add(new TimelineItem(group, sub));
                    lastGroup = group;
                }
                items.add(new TimelineItem(notif));
            }
        }
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).isHeader ? VIEW_TYPE_HEADER : VIEW_TYPE_CARD;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_HEADER) {
            View v = LayoutInflater.from(context).inflate(R.layout.item_notification_header, parent, false);
            return new HeaderViewHolder(v);
        } else {
            View v = LayoutInflater.from(context).inflate(R.layout.item_notification_card, parent, false);
            return new CardViewHolder(v);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        TimelineItem item = items.get(position);
        if (holder instanceof HeaderViewHolder) {
            ((HeaderViewHolder) holder).bind(item);
        } else if (holder instanceof CardViewHolder) {
            ((CardViewHolder) holder).bind(item.notification);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTitle, tvSubtitle;

        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTimelineGroupTitle);
            tvSubtitle = itemView.findViewById(R.id.tvTimelineGroupSubtitle);
        }

        public void bind(TimelineItem item) {
            tvTitle.setText(item.headerTitle);
            tvSubtitle.setText(item.headerSubtitle);
        }
    }

    class CardViewHolder extends RecyclerView.ViewHolder {
        private final View viewLeftStripe;
        private final FrameLayout layoutIconBg;
        private final ImageView imgTypeIcon;
        private final TextView tvTitle;
        private final View viewUnreadDot;
        private final TextView tvTime;
        private final TextView tvStatusPill;
        private final TextView tvBody;
        private final View layoutAiActions;
        private final TextView btnViewAnalysis;
        private final TextView btnDismiss;

        public CardViewHolder(@NonNull View itemView) {
            super(itemView);
            viewLeftStripe = itemView.findViewById(R.id.viewNotifLeftStripe);
            layoutIconBg = itemView.findViewById(R.id.layoutNotifIconBg);
            imgTypeIcon = itemView.findViewById(R.id.imgNotifTypeIcon);
            tvTitle = itemView.findViewById(R.id.tvNotifTitle);
            viewUnreadDot = itemView.findViewById(R.id.viewNotifUnreadDot);
            tvTime = itemView.findViewById(R.id.tvNotifTime);
            tvStatusPill = itemView.findViewById(R.id.tvNotifStatusPill);
            tvBody = itemView.findViewById(R.id.tvNotifBody);
            layoutAiActions = itemView.findViewById(R.id.layoutAiActions);
            btnViewAnalysis = itemView.findViewById(R.id.btnViewAnalysis);
            btnDismiss = itemView.findViewById(R.id.btnDismissAi);
        }

        public void bind(AppNotification notif) {
            if (notif == null) return;

            tvTitle.setText(notif.getTitle());
            tvBody.setText(notif.getBody());
            tvTime.setText(TimeUtils.formatRelative(notif.getCreatedAt()));

            viewUnreadDot.setVisibility(!notif.isRead() ? View.VISIBLE : View.GONE);

            String type = notif.getType() != null ? notif.getType().toLowerCase() : "status";
            String label = notif.getStatusLabel() != null ? notif.getStatusLabel() : "Status";
            tvStatusPill.setText(label);

            int stripeColor = ContextCompat.getColor(context, R.color.primary_blue);
            int pillBg = Color.parseColor("#EFF6FF");
            int pillTextColor = ContextCompat.getColor(context, R.color.primary_blue);
            int iconRes = R.drawable.ic_traffic_accident;

            switch (type) {
                case "ai":
                    stripeColor = ContextCompat.getColor(context, R.color.primary_blue);
                    pillBg = Color.parseColor("#DBEAFE");
                    pillTextColor = Color.parseColor("#1D4ED8");
                    iconRes = R.drawable.ic_ai_robot;
                    layoutAiActions.setVisibility(View.VISIBLE);
                    break;

                case "sos":
                    stripeColor = ContextCompat.getColor(context, R.color.emergency_red);
                    pillBg = Color.parseColor("#FEE2E2");
                    pillTextColor = Color.parseColor("#DC2626");
                    iconRes = R.drawable.ic_sos_siren;
                    layoutAiActions.setVisibility(View.GONE);
                    break;

                case "security":
                    stripeColor = Color.parseColor("#94A3B8");
                    pillBg = Color.parseColor("#F1F5F9");
                    pillTextColor = Color.parseColor("#475569");
                    iconRes = R.drawable.ic_security_check;
                    layoutAiActions.setVisibility(View.GONE);
                    break;

                case "status":
                default:
                    layoutAiActions.setVisibility(View.GONE);
                    if (label.toLowerCase().contains("resolved")) {
                        stripeColor = Color.parseColor("#10B981");
                        pillBg = Color.parseColor("#DCFCE7");
                        pillTextColor = Color.parseColor("#15803D");
                        iconRes = R.drawable.ic_security_check;
                    } else if (label.toLowerCase().contains("coordinated")) {
                        stripeColor = ContextCompat.getColor(context, R.color.primary_blue);
                        pillBg = Color.parseColor("#F3E8FF");
                        pillTextColor = Color.parseColor("#7E22CE");
                        iconRes = R.drawable.ic_traffic_accident;
                    } else {
                        stripeColor = ContextCompat.getColor(context, R.color.primary_blue);
                        pillBg = Color.parseColor("#EFF6FF");
                        pillTextColor = Color.parseColor("#1E40AF");
                        iconRes = R.drawable.ic_ambulance;
                    }
                    break;
            }

            viewLeftStripe.setBackgroundColor(stripeColor);
            imgTypeIcon.setImageResource(iconRes);
            imgTypeIcon.setColorFilter(stripeColor);

            GradientDrawable pillDrawable = new GradientDrawable();
            pillDrawable.setShape(GradientDrawable.RECTANGLE);
            pillDrawable.setCornerRadius(18);
            pillDrawable.setColor(pillBg);
            tvStatusPill.setBackground(pillDrawable);
            tvStatusPill.setTextColor(pillTextColor);

            btnViewAnalysis.setOnClickListener(v -> {
                Intent intent = new Intent(context, AiAnalysisActivity.class);
                context.startActivity(intent);
                if (!notif.isRead() && listener != null) {
                    listener.onMarkAsRead(notif);
                }
            });

            btnDismiss.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDismiss(notif);
                }
            });

            itemView.setOnClickListener(v -> {
                if (!notif.isRead() && listener != null) {
                    listener.onMarkAsRead(notif);
                }
                new AlertDialog.Builder(context)
                        .setTitle(notif.getTitle())
                        .setMessage(notif.getBody() + "\n\nReceived: " + TimeUtils.formatRelative(notif.getCreatedAt()))
                        .setPositiveButton("Close", null)
                        .show();
            });
        }
    }
}
