package com.example.minotaur.ui.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class HomeViewModel extends ViewModel {

    private final MutableLiveData<String> companyName;
    private final MutableLiveData<String> description;

    public HomeViewModel() {
        // Initialize with your static values for now
        companyName = new MutableLiveData<>("MINOTAUR!!");
        description = new MutableLiveData<>(
                "Renowned for their innovative approach to delivering investment solutions..."
        );
    }

    public LiveData<String> getCompanyName() {
        return companyName;
    }

    public LiveData<String> getDescription() {
        return description;
    }
}
