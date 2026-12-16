package com.example.finalproject10;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.finalproject10.db.DatabaseHelper;
import com.example.finalproject10.db.RecordItem;
import com.example.finalproject10.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddEditRecordActivity extends AppCompatActivity {

    private TextView tvFormTitle, tvSelectedDeadline;
    private TextInputEditText etTitle, etCategory, etDetail;
    private Spinner spinnerPriority, spinnerStatus;
    private MaterialButton btnPickDeadline, btnAddPhoto, btnSaveRecord, btnCancelRecord;
    private ImageButton btnClearDeadline, btnRemovePhoto;
    private RelativeLayout layoutPhotoContainer;
    private ImageView ivPhotoPreview;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private RecordItem existingRecord;
    private boolean isEditMode = false;

    private String selectedDeadline = "";
    private String selectedImageUri = "";

    private static final String[] PRIORITY_OPTIONS = {"High", "Medium", "Low"};
    private static final String[] STATUS_OPTIONS = {"Pending", "In Progress", "Completed", "Archived"};

    private final ActivityResultLauncher<String[]> openDocumentLauncher = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception ignored) {}
                    selectedImageUri = uri.toString();
                    displayPhotoPreview(selectedImageUri);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_record);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        tvFormTitle = findViewById(R.id.tvFormTitle);
        tvSelectedDeadline = findViewById(R.id.tvSelectedDeadline);
        etTitle = findViewById(R.id.etTitle);
        etCategory = findViewById(R.id.etCategory);
        etDetail = findViewById(R.id.etDetail);
        spinnerPriority = findViewById(R.id.spinnerPriority);
        spinnerStatus = findViewById(R.id.spinnerStatus);

        btnPickDeadline = findViewById(R.id.btnPickDeadline);
        btnClearDeadline = findViewById(R.id.btnClearDeadline);
        btnAddPhoto = findViewById(R.id.btnAddPhoto);
        btnRemovePhoto = findViewById(R.id.btnRemovePhoto);
        btnSaveRecord = findViewById(R.id.btnSaveRecord);
        btnCancelRecord = findViewById(R.id.btnCancelRecord);

        layoutPhotoContainer = findViewById(R.id.layoutPhotoContainer);
        ivPhotoPreview = findViewById(R.id.ivPhotoPreview);

        // Populate Priority Spinner
        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, PRIORITY_OPTIONS);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(priorityAdapter);

        // Populate Status Spinner
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, STATUS_OPTIONS);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(statusAdapter);

        btnPickDeadline.setOnClickListener(v -> showDateTimePicker());
        btnClearDeadline.setOnClickListener(v -> {
            selectedDeadline = "";
            tvSelectedDeadline.setText("No deadline set");
        });

        btnAddPhoto.setOnClickListener(v -> openDocumentLauncher.launch(new String[]{"image/*"}));
        btnRemovePhoto.setOnClickListener(v -> {
            selectedImageUri = "";
            layoutPhotoContainer.setVisibility(View.GONE);
        });

        int currentUserId = sessionManager.getUserId();

        if (getIntent().hasExtra("RECORD_ITEM")) {
            existingRecord = (RecordItem) getIntent().getSerializableExtra("RECORD_ITEM");
            if (existingRecord != null) {
                if (existingRecord.getUserId() != currentUserId) {
                    Toast.makeText(this, "Unauthorized access to task", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                isEditMode = true;
                tvFormTitle.setText("Edit Task / Goal");
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle("Edit Task");
                }
                etTitle.setText(existingRecord.getTitle());
                etCategory.setText(existingRecord.getCategory());
                etDetail.setText(existingRecord.getDetail());

                selectedDeadline = existingRecord.getDeadline() != null ? existingRecord.getDeadline() : "";
                if (!selectedDeadline.isEmpty()) {
                    tvSelectedDeadline.setText("Due: " + selectedDeadline);
                }

                selectedImageUri = existingRecord.getImageUri() != null ? existingRecord.getImageUri() : "";
                if (!selectedImageUri.isEmpty()) {
                    displayPhotoPreview(selectedImageUri);
                }

                for (int i = 0; i < PRIORITY_OPTIONS.length; i++) {
                    if (PRIORITY_OPTIONS[i].equalsIgnoreCase(existingRecord.getPriority())) {
                        spinnerPriority.setSelection(i);
                        break;
                    }
                }

                for (int i = 0; i < STATUS_OPTIONS.length; i++) {
                    if (STATUS_OPTIONS[i].equalsIgnoreCase(existingRecord.getStatus())) {
                        spinnerStatus.setSelection(i);
                        break;
                    }
                }
            }
        } else {
            tvFormTitle.setText("Add Task / Goal");
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Add Task");
            }
        }

        btnSaveRecord.setOnClickListener(v -> saveRecord());
        btnCancelRecord.setOnClickListener(v -> confirmCancel());
    }

    private void showDateTimePicker() {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);

            new TimePickerDialog(this, (timeView, hourOfDay, minute) -> {
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                calendar.set(Calendar.MINUTE, minute);

                selectedDeadline = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(calendar.getTime());
                tvSelectedDeadline.setText("Due: " + selectedDeadline);
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show();

        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void displayPhotoPreview(String uriString) {
        if (uriString == null || uriString.isEmpty()) {
            layoutPhotoContainer.setVisibility(View.GONE);
            return;
        }
        try {
            Uri imageUri = Uri.parse(uriString);
            ivPhotoPreview.setImageURI(imageUri);
            layoutPhotoContainer.setVisibility(View.VISIBLE);
        } catch (Exception e) {
            layoutPhotoContainer.setVisibility(View.GONE);
        }
    }

    private void saveRecord() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String category = etCategory.getText() != null ? etCategory.getText().toString().trim() : "";
        String detail = etDetail.getText() != null ? etDetail.getText().toString().trim() : "";
        String priority = spinnerPriority.getSelectedItem() != null ? spinnerPriority.getSelectedItem().toString() : "Medium";
        String status = spinnerStatus.getSelectedItem() != null ? spinnerStatus.getSelectedItem().toString() : "Pending";

        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Task title is required");
            etTitle.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(category)) {
            etCategory.setError("Category tag is required");
            etCategory.requestFocus();
            return;
        }

        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        int currentUserId = sessionManager.getUserId();

        if (isEditMode) {
            if (existingRecord.getUserId() != currentUserId) {
                Toast.makeText(this, "Unauthorized operation", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            existingRecord.setTitle(title);
            existingRecord.setCategory(category);
            existingRecord.setDetail(detail);
            existingRecord.setDeadline(selectedDeadline);
            existingRecord.setImageUri(selectedImageUri);
            existingRecord.setPriority(priority);
            existingRecord.setStatus(status);

            boolean success = dbHelper.updateRecord(existingRecord);
            if (success) {
                Toast.makeText(this, "Task updated successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update task", Toast.LENGTH_SHORT).show();
            }
        } else {
            RecordItem newRecord = new RecordItem(0, currentUserId, title, category, detail, selectedDeadline, selectedImageUri, priority, status, currentDate);

            boolean success = dbHelper.insertRecord(newRecord);
            if (success) {
                Toast.makeText(this, "Task added successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to add task", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void confirmCancel() {
        new AlertDialog.Builder(this)
                .setTitle("Discard Changes?")
                .setMessage("Are you sure you want to exit without saving?")
                .setPositiveButton("Discard", (dialog, which) -> finish())
                .setNegativeButton("Keep Editing", null)
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            confirmCancel();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
