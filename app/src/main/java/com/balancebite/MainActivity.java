package com.balancebite;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.Toast;
import com.balancebite.ui.OnboardingActivity;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        FirebaseAuth auth = FirebaseAuth.getInstance();
        
        // Uncomment to use Firebase Emulator locally:
        // auth.useEmulator("10.0.2.2", 9099);
        
        if (auth.getCurrentUser() == null) {
            auth.signInAnonymously()
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        proceedToApp();
                    } else {
                        Toast.makeText(this, "Auth Failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
        } else {
            proceedToApp();
        }
    }

    private void proceedToApp() {
        startActivity(new Intent(this, OnboardingActivity.class));
        finish();
    }
}
