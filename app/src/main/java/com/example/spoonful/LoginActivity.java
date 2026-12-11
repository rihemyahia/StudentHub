package com.example.spoonful;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private Button btnLogin;
    private EditText etEmail, etPassword;
    UserPersistant userPersistant;
    SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
            intent.putExtra("prenom", sessionManager.getPrenom());
            intent.putExtra("user_id", sessionManager.getUserId());
            intent.putExtra("email", sessionManager.getEmail());
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_login);
        userPersistant = new UserPersistant(this);
        btnLogin   = findViewById(R.id.btnLogin);
        etEmail    = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        btnLogin.setOnClickListener(v -> {
            String password = etPassword.getText().toString();
            String email    = etEmail.getText().toString().trim();

            if (password.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }
            User user = userPersistant.findByEmail(email);
            if (user == null) {
                Toast.makeText(this, R.string.msg_email_inconnu, Toast.LENGTH_SHORT).show();
                return;
            }
            if (!PasswordUtils.verifyPassword(password, user.getPassword())) {
                Toast.makeText(this, R.string.msg_connexion_ko, Toast.LENGTH_SHORT).show();
                return;
            }

            sessionManager.createSession(user.getId(), user.getPrenom(), user.getEmail());

            Toast.makeText(this, R.string.msg_connexion_ok, Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
            intent.putExtra("prenom", user.getPrenom());
            intent.putExtra("user_id", user.getId());
            intent.putExtra("email", user.getEmail());
            startActivity(intent);
            finish();
        });

        TextView tvGoRegister = findViewById(R.id.tvGoRegister);
        tvGoRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
            finish();});
    }
}
