package com.example.finalproject10.adapter;

import android.graphics.Color;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.finalproject10.R;
import com.example.finalproject10.db.RecordItem;

import java.util.List;

public class RecordAdapter extends RecyclerView.Adapter<RecordAdapter.RecordViewHolder> {

    public interface OnRecordActionListener {
        void onEdit(RecordItem record);
        void onDelete(RecordItem record);
        void onToggleComplete(RecordItem record);
    }

    private List<RecordItem> recordList;
    private final OnRecordActionListener actionListener;

    public RecordAdapter(List<RecordItem> recordList, OnRecordActionListener actionListener) {
        this.recordList = recordList;
        this.actionListener = actionListener;
    }

    public void updateList(List<RecordItem> newList) {
        this.recordList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_record, parent, false);
        return new RecordViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecordViewHolder holder, int position) {
        RecordItem record = recordList.get(position);
        holder.tvTitle.setText(record.getTitle());
        holder.tvCategory.setText(record.getCategory());
        holder.tvDetail.setText(record.getDetail());
        holder.tvStatus.setText(record.getStatus());
        holder.tvDate.setText(record.getDateCreated());

        // Deadline
        if (record.getDeadline() != null && !record.getDeadline().isEmpty()) {
            holder.tvDeadline.setText("Due: " + record.getDeadline());
            holder.tvDeadline.setVisibility(View.VISIBLE);
        } else {
            holder.tvDeadline.setVisibility(View.GONE);
        }

        // Priority Badge Color
        String priority = record.getPriority() != null ? record.getPriority() : "Medium";
        holder.tvPriority.setText(priority.toUpperCase());
        if ("High".equalsIgnoreCase(priority)) {
            holder.tvPriority.setTextColor(Color.parseColor("#C62828"));
            holder.tvPriority.setBackgroundColor(Color.parseColor("#FFEBEE"));
        } else if ("Low".equalsIgnoreCase(priority)) {
            holder.tvPriority.setTextColor(Color.parseColor("#1565C0"));
            holder.tvPriority.setBackgroundColor(Color.parseColor("#E3F2FD"));
        } else {
            holder.tvPriority.setTextColor(Color.parseColor("#E65100"));
            holder.tvPriority.setBackgroundColor(Color.parseColor("#FFF3E0"));
        }

        // Photo Thumbnail
        if (record.getImageUri() != null && !record.getImageUri().isEmpty()) {
            try {
                holder.ivThumbnail.setImageURI(Uri.parse(record.getImageUri()));
                holder.ivThumbnail.setVisibility(View.VISIBLE);
            } catch (Exception e) {
                holder.ivThumbnail.setVisibility(View.GONE);
            }
        } else {
            holder.ivThumbnail.setVisibility(View.GONE);
        }

        // Status Badge Color
        boolean isCompleted = "Completed".equalsIgnoreCase(record.getStatus());
        if (isCompleted) {
            holder.tvStatus.setTextColor(Color.parseColor("#2E7D32"));
            holder.tvStatus.setBackgroundColor(Color.parseColor("#E8F5E9"));
            holder.btnComplete.setColorFilter(Color.parseColor("#2E7D32"));
        } else {
            holder.tvStatus.setTextColor(Color.parseColor("#E65100"));
            holder.tvStatus.setBackgroundColor(Color.parseColor("#FFF3E0"));
            holder.btnComplete.setColorFilter(Color.parseColor("#B0BEC5"));
        }

        holder.btnComplete.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onToggleComplete(record);
            }
        });

        holder.btnEdit.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onEdit(record);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onDelete(record);
            }
        });
    }

    @Override
    public int getItemCount() {
        return recordList != null ? recordList.size() : 0;
    }

    static class RecordViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCategory, tvDetail, tvDeadline, tvPriority, tvStatus, tvDate;
        ImageView ivThumbnail;
        ImageButton btnComplete, btnEdit, btnDelete;

        public RecordViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvRecordTitle);
            tvCategory = itemView.findViewById(R.id.tvRecordCategory);
            tvDetail = itemView.findViewById(R.id.tvRecordDetail);
            tvDeadline = itemView.findViewById(R.id.tvRecordDeadline);
            tvPriority = itemView.findViewById(R.id.tvRecordPriority);
            tvStatus = itemView.findViewById(R.id.tvRecordStatus);
            tvDate = itemView.findViewById(R.id.tvRecordDate);
            ivThumbnail = itemView.findViewById(R.id.ivTaskPhotoThumbnail);
            btnComplete = itemView.findViewById(R.id.btnCompleteRecord);
            btnEdit = itemView.findViewById(R.id.btnEditRecord);
            btnDelete = itemView.findViewById(R.id.btnDeleteRecord);
        }
    }
}
