
package com.example.spoonful;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    private TextView tvEmail, tvWelcome;
    private Button btnLogout, btnSubjects, btnAddTask;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Initialiser les vues
        btnSubjects = findViewById(R.id.btnSubjects);
        btnLogout = findViewById(R.id.btnLogout);
        btnAddTask = findViewById(R.id.btnAddTask);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvEmail = findViewById(R.id.tvEmail);

        // Récupérer les informations de l'utilisateur connecté
        userId = getIntent().getIntExtra("user_id", -1);

        String prenom = getIntent().getStringExtra("prenom");
        String email = getIntent().getStringExtra("email");

        // Afficher les informations
        tvWelcome.setText(getString(R.string.home_bienvenue, prenom));
        tvEmail.setText(email);

        // Ouvrir la gestion des matières
        btnSubjects.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    SubjectsActivity.class
            );

            intent.putExtra("user_id", userId);
            startActivity(intent);
        });

        // Ouvrir le formulaire d'ajout d'une tâche
        btnAddTask.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    TasksActivity.class
            );

            intent.putExtra("user_id", userId);
            startActivity(intent);
        });

        // Déconnexion
        btnLogout.setOnClickListener(v -> {

            SessionManager sessionManager =
                    new SessionManager(HomeActivity.this);

            sessionManager.logout();

            Intent intent = new Intent(
                    HomeActivity.this,
                    LoginActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });
    }
}
