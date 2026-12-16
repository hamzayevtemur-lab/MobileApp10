package com.example.finalproject10.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.finalproject10.AddEditRecordActivity;
import com.example.finalproject10.R;
import com.example.finalproject10.adapter.RecordAdapter;
import com.example.finalproject10.db.DatabaseHelper;
import com.example.finalproject10.db.RecordItem;
import com.example.finalproject10.utils.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment implements RecordAdapter.OnRecordActionListener {

    private EditText etSearch;
    private ImageButton btnClearSearch;
    private TextView tvTotalCount, tvActiveCount, tvEmptyState;
    private RecyclerView recyclerView;
    private FloatingActionButton fabAddRecord;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private RecordAdapter adapter;
    private List<RecordItem> recordList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DatabaseHelper(requireContext());
        sessionManager = new SessionManager(requireContext());

        etSearch = view.findViewById(R.id.etSearch);
        btnClearSearch = view.findViewById(R.id.btnClearSearch);
        tvTotalCount = view.findViewById(R.id.tvTotalCount);
        tvActiveCount = view.findViewById(R.id.tvActiveCount);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);
        recyclerView = view.findViewById(R.id.recyclerViewRecords);
        fabAddRecord = view.findViewById(R.id.fabAddRecord);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new RecordAdapter(recordList, this);
        recyclerView.setAdapter(adapter);

        fabAddRecord.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AddEditRecordActivity.class);
            startActivity(intent);
        });

        btnClearSearch.setOnClickListener(v -> {
            etSearch.setText("");
            btnClearSearch.setVisibility(View.GONE);
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                btnClearSearch.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);
                loadRecords(query);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        String query = etSearch.getText() != null ? etSearch.getText().toString().trim() : "";
        loadRecords(query);
    }

    private void loadRecords(String query) {
        int currentUserId = sessionManager.getUserId();
        if (currentUserId == -1) {
            recordList = new ArrayList<>();
        } else if (query.isEmpty()) {
            recordList = dbHelper.getAllRecordsForUser(currentUserId);
        } else {
            recordList = dbHelper.searchRecordsForUser(currentUserId, query);
        }

        adapter.updateList(recordList);

        int completedCount = 0;
        for (RecordItem item : recordList) {
            if ("Completed".equalsIgnoreCase(item.getStatus())) {
                completedCount++;
            }
        }

        tvTotalCount.setText(String.valueOf(recordList.size()));
        tvActiveCount.setText(String.valueOf(completedCount));

        if (recordList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onToggleComplete(RecordItem record) {
        int currentUserId = sessionManager.getUserId();
        if (record.getUserId() != currentUserId) {
            Toast.makeText(requireContext(), "Unauthorized: You do not own this task", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isCurrentlyCompleted = "Completed".equalsIgnoreCase(record.getStatus());
        String newStatus = isCurrentlyCompleted ? "In Progress" : "Completed";
        record.setStatus(newStatus);

        boolean success = dbHelper.updateRecord(record);
        if (success) {
            String msg = isCurrentlyCompleted ? "Task marked as In Progress" : "Task marked as Completed! 🎉";
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
            String query = etSearch.getText() != null ? etSearch.getText().toString().trim() : "";
            loadRecords(query);
        } else {
            Toast.makeText(requireContext(), "Failed to update status", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onEdit(RecordItem record) {
        int currentUserId = sessionManager.getUserId();
        if (record.getUserId() != currentUserId) {
            Toast.makeText(requireContext(), "Unauthorized: You do not own this task", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(requireContext(), AddEditRecordActivity.class);
        intent.putExtra("RECORD_ITEM", record);
        startActivity(intent);
    }

    @Override
    public void onDelete(RecordItem record) {
        int currentUserId = sessionManager.getUserId();
        if (record.getUserId() != currentUserId) {
            Toast.makeText(requireContext(), "Unauthorized: You do not own this task", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete task '" + record.getTitle() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean success = dbHelper.deleteRecord(record.getId(), currentUserId);
                    if (success) {
                        Toast.makeText(requireContext(), "Task deleted successfully", Toast.LENGTH_SHORT).show();
                        loadRecords(etSearch.getText() != null ? etSearch.getText().toString().trim() : "");
                    } else {
                        Toast.makeText(requireContext(), "Failed to delete task", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
