package com.balancebite.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.balancebite.R;
import com.balancebite.data.repository.SubscriptionRepository;

public class SubscriptionFragment extends Fragment {
    
    private SubscriptionRepository repo;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_subscription, container, false);
        
        TextView tvSubStatus = view.findViewById(R.id.tvSubStatus);
        
        repo = new SubscriptionRepository(requireActivity().getApplication());
        repo.getSubscription().observe(getViewLifecycleOwner(), sub -> {
            if (sub == null) {
                tvSubStatus.setText("You have no active subscription.");
            } else {
                tvSubStatus.setText("Status: " + sub.status + "\n" +
                        "Payment: " + sub.paymentStatus + "\n" +
                        "Meals: " + (sub.currentMealIds != null ? sub.currentMealIds.size() : 0));
            }
        });
        
        return view;
    }
}
