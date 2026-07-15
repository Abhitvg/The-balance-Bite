package com.balancebite.ui.adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.balancebite.R;
import com.balancebite.data.entity.Meal;
import com.balancebite.ui.MealDetailActivity;
import java.util.ArrayList;
import java.util.List;

public class MealAdapter extends RecyclerView.Adapter<MealAdapter.MealViewHolder> {

    private List<Meal> meals = new ArrayList<>();

    public void setMeals(List<Meal> newMeals) {
        this.meals = newMeals;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MealViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_meal, parent, false);
        return new MealViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MealViewHolder holder, int position) {
        Meal meal = meals.get(position);
        holder.tvMealCategory.setText(meal.category != null ? meal.category.toUpperCase() : "MEAL");
        holder.tvMealName.setText(meal.name);
        String macros = String.format("%d kcal • %dg P • %dg C • %dg F",
                meal.calories, meal.protein, meal.carbs, meal.fat);
        holder.tvMealMacros.setText(macros);

        // Click to open detail
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), MealDetailActivity.class);
            intent.putExtra("MEAL_ID", meal.id);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return meals.size();
    }

    static class MealViewHolder extends RecyclerView.ViewHolder {
        TextView tvMealCategory;
        TextView tvMealName;
        TextView tvMealMacros;

        public MealViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMealCategory = itemView.findViewById(R.id.tvMealCategory);
            tvMealName = itemView.findViewById(R.id.tvMealName);
            tvMealMacros = itemView.findViewById(R.id.tvMealMacros);
        }
    }
}
