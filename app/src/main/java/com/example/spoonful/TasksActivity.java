package com.example.spoonful;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class TasksActivity extends AppCompatActivity {

    private RecyclerView recyclerTasks;
    private TextView tvEmpty;
    private FloatingActionButton fabAddTask;

    private TaskAdapter adapter;
    private TaskPersistant taskPersistant;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tasks);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 1. Récupérer l'utilisateur connecté
        userId = getIntent().getIntExtra("user_id", -1);
        if (userId == -1) {
            SessionManager sessionManager = new SessionManager(this);
            userId = sessionManager.getUserId();
        }

        // 2. Init persistance
        taskPersistant = new TaskPersistant(this);

        // 3. Init vues
        recyclerTasks = findViewById(R.id.recyclerTasks);
        tvEmpty       = findViewById(R.id.tvEmpty);
        fabAddTask    = findViewById(R.id.fabAddTask);

        // 4. Config RecyclerView
        recyclerTasks.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(this, new ArrayList<>());
        adapter.setOnTaskClickListener(task -> {
            Intent i = new Intent(TasksActivity.this, TaskDetailsActivity.class);
            i.putExtra("task_id", task.getId());
            i.putExtra("user_id", userId);
            startActivity(i);
        });
        recyclerTasks.setAdapter(adapter);

        // 5. FAB → écran d'ajout
        fabAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(TasksActivity.this, AddTaskActivity.class);
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recharger à chaque retour (après ajout / modif / suppression)
        chargerTaches();
    }

    private void chargerTaches() {
        if (userId == -1) {
            // Aucun utilisateur connecté : on affiche l'état vide
            adapter.setTasks(new ArrayList<>());
            afficherEtatVide();
            return;
        }

        ArrayList<Task> data = taskPersistant.getAll(userId);
        adapter.setTasks(data);

        if (data.isEmpty()) {
            afficherEtatVide();
        } else {
            tvEmpty.setVisibility(View.GONE);
            recyclerTasks.setVisibility(View.VISIBLE);
        }
    }

    private void afficherEtatVide() {
        tvEmpty.setVisibility(View.VISIBLE);
        recyclerTasks.setVisibility(View.GONE);
    }
}