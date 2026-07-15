package com.balancebite.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.balancebite.R;
import com.balancebite.data.AppDatabase;
import com.balancebite.data.dao.MealDao;
import com.balancebite.data.entity.Meal;
import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class MealDetailActivity extends AppCompatActivity {

    private TextView tvMealName, tvMealCategory, tvMealDescription;
    private TextView tvCalorieValue, tvProteinValue, tvCarbsValue, tvFatValue;
    private HorizontalBarChart macroChart;
    private com.google.android.material.chip.ChipGroup chipGroupTags;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meal_detail);

        tvMealName = findViewById(R.id.tvDetailMealName);
        tvMealCategory = findViewById(R.id.tvDetailCategory);
        tvMealDescription = findViewById(R.id.tvDetailDescription);
        tvCalorieValue = findViewById(R.id.tvCalorieValue);
        tvProteinValue = findViewById(R.id.tvProteinValue);
        tvCarbsValue = findViewById(R.id.tvCarbsValue);
        tvFatValue = findViewById(R.id.tvFatValue);
        macroChart = findViewById(R.id.macroChart);
        chipGroupTags = findViewById(R.id.chipGroupDetailTags);

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        String mealId = getIntent().getStringExtra("MEAL_ID");
        if (mealId != null) {
            loadMeal(mealId);
        }
    }

    private void loadMeal(String mealId) {
        MealDao mealDao = AppDatabase.getDatabase(getApplicationContext()).mealDao();
        Executors.newSingleThreadExecutor().execute(() -> {
            Meal meal = mealDao.getMealByIdSync(mealId);
            if (meal != null) {
                runOnUiThread(() -> bindMeal(meal));
            }
        });
    }

    private void bindMeal(Meal meal) {
        tvMealName.setText(meal.name);
        tvMealCategory.setText(meal.category != null ? meal.category.toUpperCase() : "MEAL");
        tvMealDescription.setText(meal.description != null ? meal.description : "A delicious and balanced meal.");

        tvCalorieValue.setText(meal.calories + " kcal");
        tvProteinValue.setText(meal.protein + "g");
        tvCarbsValue.setText(meal.carbs + "g");
        tvFatValue.setText(meal.fat + "g");

        // Setup macro chart
        setupMacroChart(meal);

        // Add tag chips
        if (meal.tags != null) {
            for (String tag : meal.tags) {
                com.google.android.material.chip.Chip chip = new com.google.android.material.chip.Chip(this);
                chip.setText(tag);
                chip.setChipBackgroundColorResource(R.color.primary_light);
                chip.setTextColor(getResources().getColor(R.color.primary_variant, getTheme()));
                chip.setClickable(false);
                chipGroupTags.addView(chip);
            }
        }

        // Add allergen chips
        if (meal.allergens != null) {
            for (String allergen : meal.allergens) {
                com.google.android.material.chip.Chip chip = new com.google.android.material.chip.Chip(this);
                chip.setText("⚠ " + allergen);
                chip.setChipBackgroundColorResource(R.color.warning);
                chip.setTextColor(getResources().getColor(R.color.surface, getTheme()));
                chip.setClickable(false);
                chipGroupTags.addView(chip);
            }
        }
    }

    private void setupMacroChart(Meal meal) {
        List<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0, meal.protein));
        entries.add(new BarEntry(1, meal.carbs));
        entries.add(new BarEntry(2, meal.fat));

        BarDataSet dataSet = new BarDataSet(entries, "Macros");
        dataSet.setColors(
                getResources().getColor(R.color.primary, getTheme()),
                getResources().getColor(R.color.accent, getTheme()),
                getResources().getColor(R.color.highlight, getTheme())
        );
        dataSet.setValueTextSize(12f);
        dataSet.setDrawValues(true);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.6f);

        macroChart.setData(barData);
        macroChart.setFitBars(true);
        macroChart.getDescription().setEnabled(false);
        macroChart.getLegend().setEnabled(false);
        macroChart.setTouchEnabled(false);
        macroChart.setDrawGridBackground(false);

        XAxis xAxis = macroChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(new String[]{"Protein", "Carbs", "Fat"}));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);

        macroChart.getAxisLeft().setDrawGridLines(false);
        macroChart.getAxisLeft().setDrawLabels(false);
        macroChart.getAxisRight().setEnabled(false);

        macroChart.animateY(800);
        macroChart.invalidate();
    }
}
