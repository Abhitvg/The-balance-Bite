package com.balancebite.ui.onboarding;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.balancebite.R;

public class OnboardingAddressFragment extends Fragment {

    private OnboardingViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_onboarding_address, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);

        EditText etStreet = view.findViewById(R.id.etStreet);
        EditText etCity = view.findViewById(R.id.etCity);
        EditText etState = view.findViewById(R.id.etState);
        EditText etZip = view.findViewById(R.id.etZip);

        etStreet.addTextChangedListener(createTextWatcher(s -> viewModel.street.setValue(s)));
        etCity.addTextChangedListener(createTextWatcher(s -> viewModel.city.setValue(s)));
        etState.addTextChangedListener(createTextWatcher(s -> viewModel.state.setValue(s)));
        etZip.addTextChangedListener(createTextWatcher(s -> viewModel.zip.setValue(s)));
    }

    private TextWatcher createTextWatcher(OnTextChanged callback) {
        return new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { callback.onChanged(s.toString()); }
        };
    }

    private interface OnTextChanged {
        void onChanged(String text);
    }
}
