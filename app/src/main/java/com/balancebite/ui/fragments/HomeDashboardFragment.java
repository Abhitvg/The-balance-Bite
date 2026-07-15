package com.balancebite.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.balancebite.R;
import com.balancebite.data.AppDatabase;
import com.balancebite.data.dao.WaterLogDao;
import com.balancebite.data.entity.Meal;
import com.balancebite.data.entity.WaterLog;
import com.balancebite.data.repository.MealRepository;
import com.balancebite.data.repository.SubscriptionRepository;
import com.balancebite.data.repository.UserRepository;
import com.balancebite.ui.CheckoutActivity;
import com.balancebite.ui.adapter.MealAdapter;
import com.balancebite.ui.views.WaterIntakeView;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class HomeDashboardFragment extends Fragment {

    private UserRepository userRepository;
    private SubscriptionRepository subscriptionRepository;
    private MealRepository mealRepository;
    private WaterLogDao waterLogDao;

    private TextView tvWelcome, tvCalories, tvSubscriptionStatus, tvSafetyMessage;
    private MaterialCardView cardSafetyAlert;
    private RecyclerView rvMeals;
    private MealAdapter mealAdapter;
    private WaterIntakeView waterIntakeView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home_dashboard, container, false);
        
        userRepository = new UserRepository(requireActivity().getApplication());
        subscriptionRepository = new SubscriptionRepository(requireActivity().getApplication());
        mealRepository = new MealRepository(requireActivity().getApplication());
        waterLogDao = AppDatabase.getDatabase(requireContext()).waterLogDao();

        tvWelcome = view.findViewById(R.id.tvWelcome);
        tvCalories = view.findViewById(R.id.tvCalories);
        tvSubscriptionStatus = view.findViewById(R.id.tvSubscriptionStatus);
        cardSafetyAlert = view.findViewById(R.id.cardSafetyAlert);
        tvSafetyMessage = view.findViewById(R.id.tvSafetyMessage);
        rvMeals = view.findViewById(R.id.rvMeals);
        waterIntakeView = view.findViewById(R.id.waterIntakeView);

        rvMeals.setLayoutManager(new LinearLayoutManager(getContext()));
        mealAdapter = new MealAdapter();
        rvMeals.setAdapter(mealAdapter);

        Button btnAction = view.findViewById(R.id.btnAction);

        // Water intake buttons
        Button btnWaterPlus = view.findViewById(R.id.btnWaterPlus);
        Button btnWaterMinus = view.findViewById(R.id.btnWaterMinus);

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        // Observe water log
        waterLogDao.getByDate(today).observe(getViewLifecycleOwner(), waterLog -> {
            if (waterLog != null) {
                waterIntakeView.setProgress(waterLog.glasses, waterLog.goal);
            } else {
                waterIntakeView.setProgress(0, 8);
                // Create today's entry
                Executors.newSingleThreadExecutor().execute(() -> {
                    WaterLog newLog = new WaterLog();
                    newLog.date = today;
                    newLog.glasses = 0;
                    newLog.goal = 8;
                    waterLogDao.insertOrUpdate(newLog);
                });
            }
        });

        btnWaterPlus.setOnClickListener(v -> {
            int current = waterIntakeView.getGlasses();
            if (current < waterIntakeView.getGoal()) {
                Executors.newSingleThreadExecutor().execute(() -> 
                    waterLogDao.updateGlasses(today, current + 1));
            }
        });

        btnWaterMinus.setOnClickListener(v -> {
            int current = waterIntakeView.getGlasses();
            if (current > 0) {
                Executors.newSingleThreadExecutor().execute(() -> 
                    waterLogDao.updateGlasses(today, current - 1));
            }
        });

        userRepository.getUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                tvWelcome.setText("Hello, " + user.name + "!");
                tvCalories.setText((int) user.dailyCalorieTarget + " kcal");
            }
        });

        subscriptionRepository.getSubscription().observe(getViewLifecycleOwner(), subscription -> {
            if (subscription == null) {
                tvSubscriptionStatus.setText("No active subscription");
                cardSafetyAlert.setVisibility(View.GONE);
                mealAdapter.setMeals(new ArrayList<>());
                
                btnAction.setVisibility(View.VISIBLE);
                btnAction.setText("Build My Meal Plan");
                btnAction.setOnClickListener(v -> {
                    Toast.makeText(getContext(), "Building meal plan with AI...", Toast.LENGTH_SHORT).show();
                    btnAction.setEnabled(false);
                    com.google.firebase.functions.FirebaseFunctions.getInstance()
                            .getHttpsCallable("generateAIPlan")
                            .call()
                            .addOnCompleteListener(task -> {
                                btnAction.setEnabled(true);
                                if (task.isSuccessful()) {
                                    try {
                                        java.util.Map<String, Object> result = (java.util.Map<String, Object>) task.getResult().getData();
                                        java.util.List<String> mealIds = (java.util.List<String>) result.get("mealIds");
                                        
                                        com.balancebite.data.entity.Subscription sub = new com.balancebite.data.entity.Subscription();
                                        sub.id = java.util.UUID.randomUUID().toString();
                                        sub.currentMealIds = mealIds;
                                        sub.status = "pending_payment";
                                        sub.paymentStatus = "unpaid";
                                        subscriptionRepository.insertSubscription(sub);
                                        Toast.makeText(getContext(), "AI Plan Generated!", Toast.LENGTH_SHORT).show();
                                    } catch (Exception e) {
                                        Toast.makeText(getContext(), "Failed to parse AI response.", Toast.LENGTH_SHORT).show();
                                    }
                                } else {
                                    Toast.makeText(getContext(), "AI Generation failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                                }
                            });
                });
            } else {
                tvSubscriptionStatus.setText("Status: " + subscription.status.toUpperCase());
                
                if (subscription.safetyViolation) {
                    cardSafetyAlert.setVisibility(View.VISIBLE);
                    tvSafetyMessage.setText(subscription.pauseReason != null ? subscription.pauseReason : "Allergen conflict detected.");
                } else {
                    cardSafetyAlert.setVisibility(View.GONE);
                }

                if (!"paid".equals(subscription.paymentStatus)) {
                    btnAction.setVisibility(View.VISIBLE);
                    btnAction.setText("Pay Now");
                    btnAction.setOnClickListener(v -> {
                        Intent intent = new Intent(getContext(), CheckoutActivity.class);
                        intent.putExtra("SUBSCRIPTION_ID", subscription.id);
                        intent.putExtra("MEAL_COUNT", subscription.currentMealIds != null ? subscription.currentMealIds.size() : 0);
                        startActivity(intent);
                    });
                } else {
                    btnAction.setVisibility(View.GONE);
                }

                if (subscription.currentMealIds != null && !subscription.currentMealIds.isEmpty()) {
                    mealRepository.getAllMeals().observe(getViewLifecycleOwner(), allMeals -> {
                        if (allMeals != null) {
                            List<Meal> planMeals = new ArrayList<>();
                            for (Meal meal : allMeals) {
                                if (subscription.currentMealIds.contains(meal.id)) {
                                    planMeals.add(meal);
                                }
                            }
                            mealAdapter.setMeals(planMeals);
                        }
                    });
                } else {
                    mealAdapter.setMeals(new ArrayList<>());
                }
            }
        });

        return view;
    }
}
