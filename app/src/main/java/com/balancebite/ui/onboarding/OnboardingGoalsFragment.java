package com.balancebite.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.balancebite.R;

public class OnboardingGoalsFragment extends Fragment {

    private OnboardingViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_onboarding_goals, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);

        Spinner spinnerFitnessGoal = view.findViewById(R.id.spinnerFitnessGoal);
        Spinner spinnerDiet = view.findViewById(R.id.spinnerDiet);

        String[] fitnessGoals = {"Lose Weight", "Maintain Weight", "Build Muscle"};
        ArrayAdapter<String> goalAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, fitnessGoals);
        goalAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFitnessGoal.setAdapter(goalAdapter);

        String[] diets = {"None", "Vegetarian", "Vegan", "Keto", "Paleo"};
        ArrayAdapter<String> dietAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, diets);
        dietAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDiet.setAdapter(dietAdapter);

        spinnerFitnessGoal.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                viewModel.fitnessGoal.setValue(fitnessGoals[position]);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerDiet.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                viewModel.dietaryPreference.setValue(diets[position]);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }
}
