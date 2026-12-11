package com.taskflow.app.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.taskflow.app.R;
import com.taskflow.app.db.DBHelper;
import com.taskflow.app.model.User;
import com.taskflow.app.util.Nav;
import com.taskflow.app.util.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private TextView tvMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        tvMessage = findViewById(R.id.tvMessage);
        Button btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> attemptLogin());

        findViewById(R.id.btnDemoManager).setOnClickListener(v -> quickLogin("manager", "manager123"));
        findViewById(R.id.btnDemoAdmin).setOnClickListener(v -> quickLogin("admin", "admin123"));
        findViewById(R.id.btnDemoRahul).setOnClickListener(v -> quickLogin("rahul", "rahul123"));
        findViewById(R.id.btnDemoNeha).setOnClickListener(v -> quickLogin("neha", "neha123"));
    }

    private void quickLogin(String username, String password) {
        etUsername.setText(username);
        etPassword.setText(password);
        attemptLogin();
    }

    private void attemptLogin() {
        tvMessage.setText("");
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty()) {
            etUsername.setError("Username required");
            etUsername.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("Password required");
            etPassword.requestFocus();
            return;
        }

        User user = DBHelper.get(this).login(username, password);
        if (user == null) {
            tvMessage.setText("Invalid username or password.");
            return;
        }
        if (!"Active".equals(user.status)) {
            tvMessage.setText("Your account is inactive. Contact admin.");
            return;
        }

        new SessionManager(this).save(user);
        Nav.goHome(this, user.role);
    }
}
