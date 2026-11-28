package com.example.spoonful;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    private TextView tvEmail, tvWelcome;
    private Button btnLogout,btnSubjects;
    private int userId;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
btnSubjects=findViewById(R.id.btnSubjects);
        tvWelcome = findViewById(R.id.tvWelcome);
        tvEmail   = findViewById(R.id.tvEmail);
        btnLogout = findViewById(R.id.btnLogout);
        userId = getIntent().getIntExtra("user_id", -1);
        // 2. Récupérer les extras
        String prenom = getIntent().getStringExtra("prenom");
        String email  = getIntent().getStringExtra("email");

        // 3. Remplir les vues
        tvWelcome.setText(getString(R.string.home_bienvenue, prenom));
        tvEmail.setText(email);
        btnSubjects.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, SubjectsActivity.class);
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> {
            SessionManager sessionManager = new SessionManager(HomeActivity.this);
            sessionManager.logout();

            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);
            finish();
        });
    }
}