package com.balancebite.ui.onboarding;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import java.util.ArrayList;
import java.util.List;

public class OnboardingViewModel extends ViewModel {
    public MutableLiveData<String> name = new MutableLiveData<>("");
    public MutableLiveData<String> sex = new MutableLiveData<>("Male");
    public MutableLiveData<Integer> age = new MutableLiveData<>(0);
    
    public MutableLiveData<Double> weight = new MutableLiveData<>(0.0);
    public MutableLiveData<Double> height = new MutableLiveData<>(0.0);
    public MutableLiveData<String> activityLevel = new MutableLiveData<>("Sedentary");
    
    public MutableLiveData<String> fitnessGoal = new MutableLiveData<>("Maintain Weight");
    public MutableLiveData<String> dietaryPreference = new MutableLiveData<>("None");
    
    public MutableLiveData<List<String>> allergens = new MutableLiveData<>(new ArrayList<>());

    public MutableLiveData<String> street = new MutableLiveData<>("");
    public MutableLiveData<String> city = new MutableLiveData<>("");
    public MutableLiveData<String> state = new MutableLiveData<>("");
    public MutableLiveData<String> zip = new MutableLiveData<>("");
}
