package com.balancebite.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.balancebite.R;
import java.util.ArrayList;
import java.util.List;

public class OnboardingAllergensFragment extends Fragment {

    private OnboardingViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_onboarding_allergens, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);
        LinearLayout container = view.findViewById(R.id.allergensContainer);

        String[] commonAllergens = {"Nuts", "Dairy", "Gluten", "Soy", "Eggs", "Shellfish", "Fish"};
        
        for (String allergen : commonAllergens) {
            CheckBox cb = new CheckBox(requireContext());
            cb.setText(allergen);
            cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
                List<String> current = viewModel.allergens.getValue();
                if (current == null) current = new ArrayList<>();
                if (isChecked) {
                    if (!current.contains(allergen)) current.add(allergen);
                } else {
                    current.remove(allergen);
                }
                viewModel.allergens.setValue(current);
            });
            container.addView(cb);
        }
    }
}
