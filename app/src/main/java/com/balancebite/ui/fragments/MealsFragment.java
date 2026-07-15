package com.balancebite.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.balancebite.R;
import com.balancebite.data.repository.MealRepository;
import androidx.appcompat.widget.SearchView;
import com.google.android.material.chip.ChipGroup;
import com.balancebite.data.entity.Meal;
import com.balancebite.ui.adapter.MealAdapter;
import java.util.List;
import java.util.ArrayList;

public class MealsFragment extends Fragment {
    
    private MealRepository mealRepository;
    private MealAdapter adapter;
    private List<Meal> allMeals = new ArrayList<>();
    
    private String currentQuery = "";
    private int currentFilterId = R.id.chipAll;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_meals, container, false);
        
        RecyclerView rv = view.findViewById(R.id.rvAllMeals);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new MealAdapter();
        rv.setAdapter(adapter);

        SearchView searchView = view.findViewById(R.id.searchView);
        ChipGroup chipGroupFilters = view.findViewById(R.id.chipGroupFilters);

        mealRepository = new MealRepository(requireActivity().getApplication());
        mealRepository.getAllMeals().observe(getViewLifecycleOwner(), meals -> {
            if (meals != null) {
                allMeals = meals;
                applyFilters();
            } else {
                allMeals = new ArrayList<>();
                adapter.setMeals(allMeals);
            }
        });

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                currentQuery = newText.toLowerCase().trim();
                applyFilters();
                return true;
            }
        });

        chipGroupFilters.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                currentFilterId = checkedIds.get(0);
            } else {
                currentFilterId = R.id.chipAll;
            }
            applyFilters();
        });

        return view;
    }

    private void applyFilters() {
        List<Meal> filtered = new ArrayList<>();
        for (Meal meal : allMeals) {
            // Text Search
            if (!currentQuery.isEmpty() && !meal.name.toLowerCase().contains(currentQuery)) {
                continue;
            }
            
            // Chip Filters
            boolean matchesFilter = true;
            if (currentFilterId == R.id.chipUnder500) {
                if (meal.calories >= 500) matchesFilter = false;
            } else if (currentFilterId == R.id.chipVegan) {
                if (meal.allergens != null && (meal.allergens.contains("dairy") || meal.allergens.contains("eggs") || meal.allergens.contains("meat"))) {
                     // Very naive vegan check for demo
                     matchesFilter = false;
                }
            } else if (currentFilterId == R.id.chipHighProtein) {
                if (meal.protein < 30) matchesFilter = false;
            }

            if (matchesFilter) {
                filtered.add(meal);
            }
        }
        adapter.setMeals(filtered);
    }
}
