package com.balancebite.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.balancebite.R;
import com.google.firebase.functions.FirebaseFunctions;
import com.stripe.android.PaymentConfiguration;
import com.stripe.android.paymentsheet.PaymentSheet;
import com.stripe.android.paymentsheet.PaymentSheetResult;

import java.util.HashMap;
import java.util.Map;

public class CheckoutActivity extends AppCompatActivity {
    private static final String TAG = "CheckoutActivity";

    private String paymentIntentClientSecret;
    private PaymentSheet paymentSheet;

    private TextView tvOrderDetails;
    private TextView tvOrderTotal;
    private Button btnPay;
    private ProgressBar progressBar;

    private String subscriptionId;
    private int mealCount;
    
    private PaymentSheet.CustomerConfiguration customerConfig;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        // Initialize Stripe with a test publishable key (this should come from your backend/config in production)
        PaymentConfiguration.init(getApplicationContext(), "pk_test_placeholder");

        tvOrderDetails = findViewById(R.id.tvOrderDetails);
        tvOrderTotal = findViewById(R.id.tvOrderTotal);
        btnPay = findViewById(R.id.btnPay);
        progressBar = findViewById(R.id.progressBar);

        paymentSheet = new PaymentSheet(this, this::onPaymentSheetResult);

        // Retrieve subscription ID from Intent
        subscriptionId = getIntent().getStringExtra("SUBSCRIPTION_ID");
        mealCount = getIntent().getIntExtra("MEAL_COUNT", 0);

        if (subscriptionId == null || mealCount == 0) {
            Toast.makeText(this, "Invalid checkout state.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Display pre-calculated total (10 dollars/meal is matching the backend)
        int totalCents = mealCount * 1000;
        tvOrderDetails.setText(mealCount + " Meals Plan");
        tvOrderTotal.setText(String.format("$%.2f", totalCents / 100.0));

        btnPay.setOnClickListener(v -> presentPaymentSheet());

        fetchPaymentIntent();
    }

    private void fetchPaymentIntent() {
        FirebaseFunctions mFunctions = FirebaseFunctions.getInstance();
        Map<String, Object> data = new HashMap<>();
        data.put("subscriptionId", subscriptionId);

        mFunctions.getHttpsCallable("createPaymentIntent")
                .call(data)
                .addOnSuccessListener(result -> {
                    Map<String, Object> response = (Map<String, Object>) result.getData();
                    paymentIntentClientSecret = (String) response.get("paymentIntentClientSecret");
                    String ephemeralKeySecret = (String) response.get("ephemeralKeySecret");
                    String customerId = (String) response.get("customer");

                    customerConfig = new PaymentSheet.CustomerConfiguration(
                            customerId,
                            ephemeralKeySecret
                    );

                    btnPay.setEnabled(true);
                    progressBar.setVisibility(View.GONE);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching payment intent", e);
                    Toast.makeText(this, "Failed to initialize payment.", Toast.LENGTH_SHORT).show();
                    progressBar.setVisibility(View.GONE);
                });
    }

    private void presentPaymentSheet() {
        if (paymentIntentClientSecret != null && customerConfig != null) {
            PaymentSheet.Configuration configuration = new PaymentSheet.Configuration.Builder("The Balance Bite")
                    .customer(customerConfig)
                    .build();
            paymentSheet.presentWithPaymentIntent(paymentIntentClientSecret, configuration);
        }
    }

    private void onPaymentSheetResult(PaymentSheetResult paymentSheetResult) {
        if (paymentSheetResult instanceof PaymentSheetResult.Canceled) {
            Log.d(TAG, "Payment Canceled");
        } else if (paymentSheetResult instanceof PaymentSheetResult.Failed) {
            Log.e(TAG, "Payment Failed", ((PaymentSheetResult.Failed) paymentSheetResult).getError());
            Toast.makeText(this, "Payment failed.", Toast.LENGTH_SHORT).show();
        } else if (paymentSheetResult instanceof PaymentSheetResult.Completed) {
            Log.d(TAG, "Payment Completed");
            Toast.makeText(this, "Payment successful!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        }
    }
}
