package com.example.finalproject10.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.finalproject10.LoginActivity;
import com.example.finalproject10.R;
import com.example.finalproject10.db.DatabaseHelper;
import com.example.finalproject10.db.User;
import com.example.finalproject10.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class PersonalCenterFragment extends Fragment {

    private TextView tvFullName, tvUsername, tvBio, tvEmail, tvPhone;
    private MaterialButton btnEditProfile, btnChangePassword, btnLogout;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_personal_center, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        dbHelper = new DatabaseHelper(requireContext());

        tvFullName = view.findViewById(R.id.tvProfileFullName);
        tvUsername = view.findViewById(R.id.tvProfileUsername);
        tvBio = view.findViewById(R.id.tvProfileBio);
        tvEmail = view.findViewById(R.id.tvProfileEmail);
        tvPhone = view.findViewById(R.id.tvProfilePhone);

        btnEditProfile = view.findViewById(R.id.btnEditProfile);
        btnChangePassword = view.findViewById(R.id.btnChangePassword);
        btnLogout = view.findViewById(R.id.btnLogout);

        btnEditProfile.setOnClickListener(v -> showEditProfileDialog());
        btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());
        btnLogout.setOnClickListener(v -> showLogoutConfirmationDialog());

        loadUserData();
    }

    private void loadUserData() {
        String username = sessionManager.getUsername();
        currentUser = dbHelper.getUserByUsername(username);

        if (currentUser != null) {
            tvFullName.setText(currentUser.getFullName() != null && !currentUser.getFullName().isEmpty() ? currentUser.getFullName() : currentUser.getUsername());
            tvUsername.setText("@" + currentUser.getUsername());
            tvBio.setText(currentUser.getBio() != null ? currentUser.getBio() : "No bio provided");
            tvEmail.setText(currentUser.getEmail() != null && !currentUser.getEmail().isEmpty() ? currentUser.getEmail() : "Not set");
            tvPhone.setText(currentUser.getPhone() != null && !currentUser.getPhone().isEmpty() ? currentUser.getPhone() : "Not set");
        }
    }

    private void showEditProfileDialog() {
        if (currentUser == null) return;

        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_profile, null);
        TextInputEditText etFullName = dialogView.findViewById(R.id.etDialogFullName);
        TextInputEditText etEmail = dialogView.findViewById(R.id.etDialogEmail);
        TextInputEditText etPhone = dialogView.findViewById(R.id.etDialogPhone);
        TextInputEditText etBio = dialogView.findViewById(R.id.etDialogBio);

        etFullName.setText(currentUser.getFullName());
        etEmail.setText(currentUser.getEmail());
        etPhone.setText(currentUser.getPhone());
        etBio.setText(currentUser.getBio());

        new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newName = etFullName.getText() != null ? etFullName.getText().toString().trim() : "";
                    String newEmail = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
                    String newPhone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";
                    String newBio = etBio.getText() != null ? etBio.getText().toString().trim() : "";

                    if (!TextUtils.isEmpty(newEmail) && !Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()) {
                        Toast.makeText(requireContext(), "Invalid email format", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    currentUser.setFullName(newName);
                    currentUser.setEmail(newEmail);
                    currentUser.setPhone(newPhone);
                    currentUser.setBio(newBio);

                    boolean success = dbHelper.updateUserProfile(currentUser);
                    if (success) {
                        Toast.makeText(requireContext(), "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                        loadUserData();
                    } else {
                        Toast.makeText(requireContext(), "Failed to update profile", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showChangePasswordDialog() {
        if (currentUser == null) return;

        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_change_password, null);
        TextInputEditText etOldPass = dialogView.findViewById(R.id.etOldPassword);
        TextInputEditText etNewPass = dialogView.findViewById(R.id.etNewPassword);
        TextInputEditText etConfirmPass = dialogView.findViewById(R.id.etConfirmNewPassword);

        new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setPositiveButton("Update", (dialog, which) -> {
                    String oldPass = etOldPass.getText() != null ? etOldPass.getText().toString().trim() : "";
                    String newPass = etNewPass.getText() != null ? etNewPass.getText().toString().trim() : "";
                    String confirmPass = etConfirmPass.getText() != null ? etConfirmPass.getText().toString().trim() : "";

                    if (TextUtils.isEmpty(oldPass) || TextUtils.isEmpty(newPass)) {
                        Toast.makeText(requireContext(), "Password fields cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (newPass.length() < 8) {
                        Toast.makeText(requireContext(), "New password must be at least 8 characters", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (!newPass.equals(confirmPass)) {
                        Toast.makeText(requireContext(), "New passwords do not match", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    boolean success = dbHelper.updatePassword(currentUser.getId(), oldPass, newPass);
                    if (success) {
                        Toast.makeText(requireContext(), "Password updated successfully!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(requireContext(), "Current password is incorrect", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showLogoutConfirmationDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Logout Confirmation")
                .setMessage("Are you sure you want to log out of the system?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    sessionManager.logoutUser();
                    Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(requireContext(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    if (getActivity() != null) {
                        getActivity().finish();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
