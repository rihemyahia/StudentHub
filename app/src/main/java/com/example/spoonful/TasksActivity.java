package com.example.spoonful;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;

public class TasksActivity extends AppCompatActivity {

    private RecyclerView recyclerTasks;
    private View tvEmpty;
    private ExtendedFloatingActionButton fabAddTask;
    private Spinner spFilterStatus, spFilterSubject;
    private TextView tvCounterTodo, tvCounterProgress, tvCounterDone;

    private TaskAdapter adapter;
    private TaskPersistant taskPersistant;
    private SubjectsPersistant subjectsPersistant;
    private int userId;

    private ArrayList<Subjects> subjectsList = new ArrayList<>();
    private boolean isInitialized = false;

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
        subjectsPersistant = new SubjectsPersistant(this);

        // Setup Bottom Navigation Bar
        NavigationHelper.setupBottomNav(this, R.id.nav_tasks, userId);

        // 3. Init vues
        recyclerTasks = findViewById(R.id.recyclerTasks);
        tvEmpty       = findViewById(R.id.tvEmpty);
        fabAddTask    = findViewById(R.id.fabAddTask);
        spFilterStatus = findViewById(R.id.spFilterStatus);
        spFilterSubject = findViewById(R.id.spFilterSubject);
        tvCounterTodo = findViewById(R.id.tvCounterTodo);
        tvCounterProgress = findViewById(R.id.tvCounterProgress);
        tvCounterDone = findViewById(R.id.tvCounterDone);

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

        // 5. Config Spinners (Filtres)
        setupFilters();

        // 6. FAB → écran d'ajout
        fabAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(TasksActivity.this, AddTaskActivity.class);
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });
    }

    private void setupFilters() {
        // Status filter
        String[] statuses = {
                getString(R.string.filter_all),
                getString(R.string.task_status_todo),
                getString(R.string.task_status_progress),
                getString(R.string.task_status_done)
        };
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, statuses
        );
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFilterStatus.setAdapter(statusAdapter);

        // Subject filter
        subjectsList = subjectsPersistant.getAll(userId);
        ArrayList<String> subjectNames = new ArrayList<>();
        subjectNames.add(getString(R.string.filter_all_subjects));
        for (Subjects s : subjectsList) {
            subjectNames.add(s.getName());
        }
        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, subjectNames
        );
        subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFilterSubject.setAdapter(subjectAdapter);

        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (isInitialized) {
                    chargerTaches();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        spFilterStatus.setOnItemSelectedListener(filterListener);
        spFilterSubject.setOnItemSelectedListener(filterListener);
        isInitialized = true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Rafraîchir la liste des matières pour le filtre au cas où une matière a été ajoutée
        subjectsList = subjectsPersistant.getAll(userId);
        ArrayList<String> subjectNames = new ArrayList<>();
        subjectNames.add(getString(R.string.filter_all_subjects));
        for (Subjects s : subjectsList) {
            subjectNames.add(s.getName());
        }
        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, subjectNames
        );
        subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFilterSubject.setAdapter(subjectAdapter);

        chargerTaches();
    }

    private void chargerTaches() {
        if (userId == -1) {
            adapter.setTasks(new ArrayList<>());
            afficherEtatVide();
            updateCounters();
            return;
        }

        // Mettre à jour les compteurs (Bonus 5)
        updateCounters();

        // Récupérer les filtres sélectionnés (Bonus 1 & 2)
        String selectedStatus = null;
        int statusPos = spFilterStatus != null ? spFilterStatus.getSelectedItemPosition() : 0;
        if (statusPos == 1) selectedStatus = "À faire";
        else if (statusPos == 2) selectedStatus = "En cours";
        else if (statusPos == 3) selectedStatus = "Terminée";

        int selectedSubjectId = -1;
        int subjectPos = spFilterSubject != null ? spFilterSubject.getSelectedItemPosition() : 0;
        if (subjectPos > 0 && subjectPos - 1 < subjectsList.size()) {
            selectedSubjectId = subjectsList.get(subjectPos - 1).getId();
        }

        // Récupérer les tâches filtrées et triées par date croissante (Bonus 3)
        ArrayList<Task> data = taskPersistant.getFiltered(userId, selectedStatus, selectedSubjectId, true);
        adapter.setTasks(data);

        if (data.isEmpty()) {
            afficherEtatVide();
        } else {
            tvEmpty.setVisibility(View.GONE);
            recyclerTasks.setVisibility(View.VISIBLE);
        }
    }

    private void updateCounters() {
        int[] compteurs = taskPersistant.getCompteursStatut(userId);
        if (tvCounterTodo != null) {
            tvCounterTodo.setText("À faire : " + compteurs[0]);
        }
        if (tvCounterProgress != null) {
            tvCounterProgress.setText("En cours : " + compteurs[1]);
        }
        if (tvCounterDone != null) {
            tvCounterDone.setText("Terminées : " + compteurs[2]);
        }
    }

    private void afficherEtatVide() {
        tvEmpty.setVisibility(View.VISIBLE);
        recyclerTasks.setVisibility(View.GONE);
    }
}
