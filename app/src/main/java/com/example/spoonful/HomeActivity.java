package com.example.spoonful;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    private TextView tvEmail, tvWelcome;
    private Button btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvEmail   = findViewById(R.id.tvEmail);
        btnLogout = findViewById(R.id.btnLogout);

        // 2. Récupérer les extras
        String prenom = getIntent().getStringExtra("prenom");
        String email  = getIntent().getStringExtra("email");

        // 3. Remplir les vues
        tvWelcome.setText(getString(R.string.home_bienvenue, prenom));
        tvEmail.setText(email);

        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);
            finish();
        });
    }
}