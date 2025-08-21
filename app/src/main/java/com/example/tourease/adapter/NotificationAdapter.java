package com.example.tourease.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourease.R;
import com.example.tourease.model.NotificationModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class NotificationAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_DATE_HEADER = 0;
    private static final int TYPE_NOTIFICATION = 1;

    private Context context;
    private Map<String, List<NotificationModel>> groupedNotifications;
    private List<Object> itemList = new ArrayList<>();
    private OnNotificationClickListener listener;

    public interface OnNotificationClickListener {
        void onNotificationClick(NotificationModel model);
    }

    public NotificationAdapter(Context context, Map<String, List<NotificationModel>> groupedNotifications, OnNotificationClickListener listener) {
        this.context = context;
        this.listener = listener;
        setGroupedNotifications(groupedNotifications);
    }

    public Object getItemAt(int position) {
        return itemList.get(position);
    }

    @Override
    public int getItemViewType(int position) {
        if (itemList.get(position) instanceof String) {
            return TYPE_DATE_HEADER;
        } else {
            return TYPE_NOTIFICATION;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_DATE_HEADER) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_notification_date_header, parent, false);
            return new DateHeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.item_notification, parent, false);
            return new NotificationViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder.getItemViewType() == TYPE_DATE_HEADER) {
            String date = (String) itemList.get(position);
            ((DateHeaderViewHolder) holder).tvDateHeader.setText(date);
        } else {
            NotificationModel model = (NotificationModel) itemList.get(position);
            NotificationViewHolder vh = (NotificationViewHolder) holder;

            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            vh.tvTime.setText(sdf.format(model.getTimestamp()));

            String fullTitle = model.getTitle() != null ? model.getTitle() : "No Title";
            String shortTitle = fullTitle.length() > 18 ? fullTitle.substring(0, 18) + "..." : fullTitle;
            vh.tvTitle.setText(shortTitle);

            String fullMessage = model.getMessage() != null ? model.getMessage() : "No Message";
            String shortMessage = fullMessage.length() > 19 ? fullMessage.substring(0, 19) + "..." : fullMessage;
            vh.tvMessage.setText(shortMessage);

            vh.tvReadStatus.setText(model.isRead() ? "Read" : "Unread");
            vh.tvReadStatus.setTextColor(context.getResources().getColor(
                    model.isRead() ? R.color.secondry2 : R.color.primary));

            // ✅ Set icon based on title
            String titleLower = fullTitle.toLowerCase();
            if (titleLower.contains("success")) {
                vh.imgNotificationIcon.setImageResource(R.drawable.ic_success);
            } else if (titleLower.contains("cancel")) {
                vh.imgNotificationIcon.setImageResource(R.drawable.ic_cancel);
            } else if (titleLower.contains("refund")) {
                vh.imgNotificationIcon.setImageResource(R.drawable.ic_refund);
            } else if (titleLower.contains("reminder")) {
                vh.imgNotificationIcon.setImageResource(R.drawable.ic_reminder);
            } else if (titleLower.contains("update")) {
                vh.imgNotificationIcon.setImageResource(R.drawable.ic_update);
            } else {
                vh.imgNotificationIcon.setImageResource(R.drawable.ic_notification);
            }

            // ✅ Item click logic
            vh.itemView.setOnClickListener(v -> {
                if (!model.isRead()) {
                    markAsRead(model);
                    model.setRead(true);
                    notifyItemChanged(position);
                }

                if (listener != null) {
                    listener.onNotificationClick(model); // callback to activity
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public void setGroupedNotifications(Map<String, List<NotificationModel>> groupedNotifications) {
        this.groupedNotifications = groupedNotifications;
        itemList.clear();
        for (String date : groupedNotifications.keySet()) {
            itemList.add(date);
            itemList.addAll(groupedNotifications.get(date));
        }
        notifyDataSetChanged();
    }

    private void markAsRead(NotificationModel model) {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("users")
                .document(userId)
                .collection("notifications")
                .document(model.getId())
                .update("read", true);
    }

    static class DateHeaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvDateHeader;

        public DateHeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDateHeader = itemView.findViewById(R.id.tvDateHeader);
        }
    }

    static class NotificationViewHolder extends RecyclerView.ViewHolder {
        TextView tvTime, tvTitle, tvMessage, tvReadStatus;
        ImageView imgNotificationIcon;

        public NotificationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvMessage = itemView.findViewById(R.id.tvMessage);
            tvReadStatus = itemView.findViewById(R.id.tvReadStatus);
            imgNotificationIcon = itemView.findViewById(R.id.imgNotificationIcon);
        }
    }
}
