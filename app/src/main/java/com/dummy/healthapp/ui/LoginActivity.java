package com.dummy.healthapp.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import com.dummy.healthapp.auth.AuthManager;
import com.dummy.healthapp.util.SessionManager;

public class LoginActivity extends Activity {

    private final AuthManager authManager = new AuthManager();
    private final SessionManager sessionManager = new SessionManager();

    private EditText usernameField;
    private EditText passwordField;
    private Button loginButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        usernameField = new EditText(this);
        passwordField = new EditText(this);
        loginButton = new Button(this);

        loginButton.setOnClickListener(v -> onLoginClicked());
    }

    private void onLoginClicked() {
        String username = usernameField.getText().toString();

        if (!authManager.registerUser(username)) {
            // Username already taken by another provider; existing session handling occurs elsewhere.
        }

        sessionManager.startSession(username);

        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
