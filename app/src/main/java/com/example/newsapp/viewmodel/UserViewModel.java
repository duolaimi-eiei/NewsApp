package com.example.newsapp.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import com.example.newsapp.data.entity.User;
import com.example.newsapp.data.repository.UserRepository;

public class UserViewModel extends AndroidViewModel {
    private UserRepository repository;

    public MutableLiveData<User> loginResult = new MutableLiveData<>();
    public MutableLiveData<Boolean> registerResult = new MutableLiveData<>();
    public MutableLiveData<User> currentUser = new MutableLiveData<>();

    public UserViewModel(@NonNull Application application) {
        super(application);
        repository = new UserRepository(application);
    }

    public void login(String username, String password) {
        repository.login(username, password, user -> loginResult.setValue(user));
    }

    public void register(String username, String password) {
        User newUser = new User(username, password);
        repository.register(newUser, success -> registerResult.setValue(success));
    }

    public void setCurrentUser(User user) {
        currentUser.setValue(user);
    }

    public User getCurrentUser() {
        return currentUser.getValue();
    }
}