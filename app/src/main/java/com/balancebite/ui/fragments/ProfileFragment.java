package com.balancebite.ui.fragments;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.balancebite.R;
import com.balancebite.MainActivity;
import com.balancebite.data.repository.UserRepository;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileFragment extends Fragment {

    private UserRepository userRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        userRepository = new UserRepository(requireActivity().getApplication());

        TextView tvAvatar = view.findViewById(R.id.tvAvatar);
        TextView tvProfileName = view.findViewById(R.id.tvProfileName);
        TextView tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        TextView tvBmiValue = view.findViewById(R.id.tvBmiValue);
        TextView tvCalorieTarget = view.findViewById(R.id.tvCalorieTarget);
        TextView tvGoalValue = view.findViewById(R.id.tvGoalValue);
        TextView tvAge = view.findViewById(R.id.tvAge);
        TextView tvWeight = view.findViewById(R.id.tvWeight);
        TextView tvHeight = view.findViewById(R.id.tvHeight);
        TextView tvActivity = view.findViewById(R.id.tvActivity);
        TextView tvDiet = view.findViewById(R.id.tvDiet);
        SwitchMaterial switchDarkMode = view.findViewById(R.id.switchDarkMode);

        // Set email from Firebase Auth
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (firebaseUser != null && firebaseUser.getEmail() != null) {
            tvProfileEmail.setText(firebaseUser.getEmail());
        }

        // Bind user data
        userRepository.getUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                // Avatar initials
                String initials = "";
                if (user.name != null && !user.name.isEmpty()) {
                    String[] parts = user.name.trim().split("\\s+");
                    initials = String.valueOf(parts[0].charAt(0)).toUpperCase();
                    if (parts.length > 1) {
                        initials += String.valueOf(parts[parts.length - 1].charAt(0)).toUpperCase();
                    }
                }
                tvAvatar.setText(initials);

                tvProfileName.setText(user.name != null ? user.name : "User");

                // Health stats
                if (user.height > 0 && user.weight > 0) {
                    double heightM = user.height / 100.0;
                    double bmi = user.weight / (heightM * heightM);
                    tvBmiValue.setText(String.format("%.1f", bmi));
                }
                tvCalorieTarget.setText(String.valueOf(user.dailyCalorieTarget));

                String goal = user.fitnessGoal != null ? user.fitnessGoal : "--";
                // Shorten for display
                if ("Weight Loss".equalsIgnoreCase(goal)) tvGoalValue.setText("Loss");
                else if ("Muscle Gain".equalsIgnoreCase(goal)) tvGoalValue.setText("Gain");
                else if ("Maintenance".equalsIgnoreCase(goal)) tvGoalValue.setText("Keep");
                else tvGoalValue.setText("--");

                // Personal info
                tvAge.setText(user.age > 0 ? user.age + " yrs" : "--");
                tvWeight.setText(user.weight > 0 ? String.format("%.1f kg", user.weight) : "--");
                tvHeight.setText(user.height > 0 ? String.format("%.0f cm", user.height) : "--");
                tvActivity.setText(user.activityLevel != null ? user.activityLevel : "--");
                tvDiet.setText(user.dietaryPreferences != null && !user.dietaryPreferences.isEmpty()
                        ? String.join(", ", user.dietaryPreferences)
                        : "None");
            }
        });

        // Dark mode toggle
        SharedPreferences prefs = requireContext().getSharedPreferences("app_prefs", 0);
        boolean isDarkMode = prefs.getBoolean("dark_mode", false);
        switchDarkMode.setChecked(isDarkMode);

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("dark_mode", isChecked).apply();
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        // Logout with confirmation
        view.findViewById(R.id.btnLogout).setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Log Out")
                    .setMessage("Are you sure you want to log out?")
                    .setPositiveButton("Log Out", (dialog, which) -> {
                        FirebaseAuth.getInstance().signOut();
                        Intent intent = new Intent(getContext(), MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        return view;
    }
}
