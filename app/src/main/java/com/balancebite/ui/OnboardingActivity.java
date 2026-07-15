package com.balancebite.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.balancebite.R;
import com.balancebite.data.entity.User;
import com.balancebite.data.repository.UserRepository;
import com.google.android.material.chip.Chip;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {

    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        userRepository = new UserRepository(getApplication());

        TextInputEditText etCalorieTarget = findViewById(R.id.etCalorieTarget);
        Chip chipPeanuts = findViewById(R.id.chipPeanuts);
        Chip chipDairy = findViewById(R.id.chipDairy);
        Chip chipGluten = findViewById(R.id.chipGluten);
        Button btnComplete = findViewById(R.id.btnCompleteOnboarding);

        btnComplete.setOnClickListener(v -> {
            int calories = 2000;
            try {
                calories = Integer.parseInt(etCalorieTarget.getText().toString());
            } catch (NumberFormatException e) {
                // Ignore
            }

            List<String> allergens = new ArrayList<>();
            if (chipPeanuts.isChecked()) allergens.add("peanuts");
            if (chipDairy.isChecked()) allergens.add("dairy");
            if (chipGluten.isChecked()) allergens.add("gluten");

            User user = new User();
            user.dailyCalorieTarget = calories;
            user.allergens = allergens;
            user.name = "New User"; // In a real app we'd fetch this from auth or previous screen

            userRepository.saveUser(user);

            // Navigate to Home
            Intent intent = new Intent(OnboardingActivity.this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
