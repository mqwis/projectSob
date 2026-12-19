package com.example.cursq.ui;

import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;

import com.example.cursq.R;
import com.example.cursq.api.ApiClient;
import com.example.cursq.api.EventApi;
import com.example.cursq.model.AuthRequest;
import com.example.cursq.model.AuthResponse;
import com.example.cursq.model.RegisterRequest;
import com.example.cursq.storage.AuthStore;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Два режима на одном экране: вход и регистрация. */
public class LoginActivity extends AppCompatActivity {

    private EventApi api;
    private AuthStore authStore;

    private TextView titleText;
    private TextInputLayout nameLayout;
    private TextInputEditText loginInput;
    private TextInputEditText passwordInput;
    private TextInputEditText nameInput;
    private Button submitButton;
    private TextView switchModeButton;
    private ProgressBar progressBar;

    private boolean registerMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        api = ApiClient.get(this);
        authStore = new AuthStore(this);
        if (authStore.isLoggedIn()) {
            openEvents();
            return;
        }

        titleText = findViewById(R.id.titleText);
        nameLayout = findViewById(R.id.nameLayout);
        loginInput = findViewById(R.id.loginInput);
        passwordInput = findViewById(R.id.passwordInput);
        nameInput = findViewById(R.id.nameInput);
        submitButton = findViewById(R.id.submitButton);
        switchModeButton = findViewById(R.id.switchModeButton);
        progressBar = findViewById(R.id.progressBar);

        submitButton.setOnClickListener(v -> submit());
        switchModeButton.setOnClickListener(v -> setRegisterMode(!registerMode));
        setRegisterMode(false);
    }

    private void setRegisterMode(boolean enabled) {
        registerMode = enabled;
        titleText.setText(enabled ? R.string.register_title : R.string.login_title);
        submitButton.setText(enabled ? R.string.action_register : R.string.action_login);
        switchModeButton.setText(enabled
                ? R.string.action_switch_to_login
                : R.string.action_switch_to_register);
        nameLayout.setVisibility(enabled ? View.VISIBLE : View.GONE);
    }

    private void submit() {
        String login = text(loginInput);
        String password = text(passwordInput);
        String name = text(nameInput);
        if (login.isEmpty() || password.isEmpty() || (registerMode && name.isEmpty())) {
            toast(R.string.error_empty_fields);
            return;
        }

        setLoading(true);
        Call<AuthResponse> call = registerMode
                ? api.register(new RegisterRequest(login, password, name))
                : api.login(new AuthRequest(login, password));

        call.enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(@NonNull Call<AuthResponse> call, @NonNull Response<AuthResponse> response) {
                setLoading(false);
                AuthResponse body = response.body();
                if (response.isSuccessful() && body != null) {
                    // Идентификатор пользователя клиенту нужен, чтобы отличать свои события.
                    String userName = body.getName() == null ? name : body.getName();
                    long userId = body.getUserId() == null ? -1L : body.getUserId();
                    authStore.save(body.getToken(), login, userName, userId);
                    openEvents();
                    return;
                }
                String message = ApiClient.errorMessage(response);
                if (message != null) {
                    toast(message);
                } else if (response.code() == 401) {
                    toast("Неверный логин или пароль");
                } else if (response.code() == 409) {
                    toast("Такой логин уже занят");
                } else {
                    toast(R.string.error_unknown);
                }
            }

            @Override
            public void onFailure(@NonNull Call<AuthResponse> call, @NonNull Throwable t) {
                setLoading(false);
                toast(R.string.error_network);
            }
        });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        submitButton.setEnabled(!loading);
        switchModeButton.setEnabled(!loading);
    }

    private String text(TextInputEditText input) {
        CharSequence value = input.getText();
        return value == null ? "" : value.toString().trim();
    }

    private void openEvents() {
        startActivity(new Intent(this, EventListActivity.class));
        finish();
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void toast(int resId) {
        Toast.makeText(this, resId, Toast.LENGTH_LONG).show();
    }
}
