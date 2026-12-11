package com.example.spoonful;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;

public class HomeActivity extends AppCompatActivity {

    private TextView tvEmail, tvWelcome;
    private TextView tvStatSubjects, tvStatTodo, tvStatInProgress, tvStatCompleted, tvCompletionPercent;
    private LinearProgressIndicator pbCompletionRate;
    private Button btnLogout, btnSubjects, btnAddTask, btnViewTasks;
    private int userId;

    private TaskPersistant taskPersistant;
    private SubjectsPersistant subjectsPersistant;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Demander la permission de notification (Android 13+)
        NotificationHelper.requestNotificationPermission(this);

        // Initialiser les DAO
        taskPersistant = new TaskPersistant(this);
        subjectsPersistant = new SubjectsPersistant(this);

        // Initialiser les vues
        btnSubjects = findViewById(R.id.btnSubjects);
        btnLogout = findViewById(R.id.btnLogout);
        btnAddTask = findViewById(R.id.btnAddTask);
        btnViewTasks = findViewById(R.id.btnViewTasks);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvEmail = findViewById(R.id.tvEmail);

        // Dashboard stats views
        tvStatSubjects = findViewById(R.id.tvStatSubjects);
        tvStatTodo = findViewById(R.id.tvStatTodo);
        tvStatInProgress = findViewById(R.id.tvStatInProgress);
        tvStatCompleted = findViewById(R.id.tvStatCompleted);
        tvCompletionPercent = findViewById(R.id.tvCompletionPercent);
        pbCompletionRate = findViewById(R.id.pbCompletionRate);

        // Récupérer les informations de l'utilisateur connecté
        SessionManager sessionManager = new SessionManager(this);
        userId = getIntent().getIntExtra("user_id", -1);
        if (userId <= 0) {
            userId = sessionManager.getUserId();
        }

        String prenom = getIntent().getStringExtra("prenom");
        if (prenom == null || prenom.isEmpty()) {
            prenom = sessionManager.getPrenom();
        }

        String email = getIntent().getStringExtra("email");
        if (email == null || email.isEmpty()) {
            email = sessionManager.getEmail();
        }

        // Setup Bottom Navigation Bar
        NavigationHelper.setupBottomNav(this, R.id.nav_home, userId);

        // Afficher les informations
        if (prenom != null && !prenom.isEmpty()) {
            tvWelcome.setText(getString(R.string.home_bienvenue, prenom));
        } else {
            tvWelcome.setText(R.string.app_name);
        }
        tvEmail.setText(email != null ? email : "");

        // Ouvrir la gestion des matières
        btnSubjects.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, SubjectsActivity.class);
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });

        // Ouvrir la liste des tâches
        if (btnViewTasks != null) {
            btnViewTasks.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, TasksActivity.class);
                intent.putExtra("user_id", userId);
                startActivity(intent);
            });
        }

        // Ouvrir le formulaire d'ajout d'une tâche
        btnAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, AddTaskActivity.class);
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });

        // Déconnexion
        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData();
    }

    /**
     * Charge et met à jour dynamiquement les statistiques du tableau de bord.
     */
    private void loadDashboardData() {
        if (userId <= 0) return;

        // Nombre de matières
        ArrayList<Subjects> subjects = subjectsPersistant.getAll(userId);
        int subjectCount = (subjects != null) ? subjects.size() : 0;
        tvStatSubjects.setText(String.valueOf(subjectCount));

        // Statistiques des tâches
        int[] compteurs = taskPersistant.getCompteursStatut(userId);
        int todo = compteurs[0];
        int inProgress = compteurs[1];
        int completed = compteurs[2];

        tvStatTodo.setText(String.valueOf(todo));
        tvStatInProgress.setText(String.valueOf(inProgress));
        tvStatCompleted.setText(String.valueOf(completed));

        int totalTasks = todo + inProgress + completed;
        int completionRate = totalTasks > 0 ? (completed * 100) / totalTasks : 0;

        tvCompletionPercent.setText(getString(R.string.home_completion_rate_format, completionRate));
        pbCompletionRate.setProgress(completionRate);
    }
}
