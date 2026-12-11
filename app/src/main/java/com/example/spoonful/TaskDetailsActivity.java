package com.example.spoonful;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class TaskDetailsActivity extends AppCompatActivity {

    // Doit correspondre aux valeurs utilisées dans le Spinner
    private static final String[] STATUTS = {"À faire", "En cours", "Terminée"};

    private TextView tvTitle, tvSubject, tvDate, tvDescription, tvPriority, tvStatus;
    private Spinner spStatus;
    private Button btnEdit, btnDelete, btnFocus;

    private TaskPersistant taskPersistant;
    private Task task;
    private int userId;
    private boolean spinnerInitialise = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_details);

        // Session
        SharedPreferences prefs = getSharedPreferences("session", MODE_PRIVATE);
        userId = prefs.getInt("userId", -1);

        taskPersistant = new TaskPersistant(this);
        SessionManager sessionManager=new SessionManager(this);
if(userId==-1 ){
    userId=sessionManager.getUserId();

}
        // Récupérer l'id passé par TasksActivity
        int taskId = getIntent().getIntExtra("task_id", -1);
        if (taskId == -1 || userId == -1) {
            Toast.makeText(this, R.string.task_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        task = taskPersistant.findById(taskId, userId);
        if (task == null) {
            Toast.makeText(this, R.string.task_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Init vues
        tvTitle       = findViewById(R.id.tvTitle);
        tvSubject     = findViewById(R.id.tvSubject);
        tvDate        = findViewById(R.id.tvDate);
        tvDescription = findViewById(R.id.tvDescription);
        tvPriority    = findViewById(R.id.tvPriority);
        tvStatus      = findViewById(R.id.tvStatus);
        spStatus      = findViewById(R.id.spStatus);
        btnEdit       = findViewById(R.id.btnEdit);
        btnDelete     = findViewById(R.id.btnDelete);
        btnFocus      = findViewById(R.id.btnFocus);

        // Bottom Navigation Bar
        NavigationHelper.setupBottomNav(this, R.id.nav_tasks, userId);

        afficherTache();

        // Spinner statut
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, STATUTS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStatus.setAdapter(adapter);

        // Position initiale = statut actuel
        int pos = indexStatut(task.getStatus());
        if (pos >= 0) spStatus.setSelection(pos);

        spStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Ignorer la sélection initiale
                if (!spinnerInitialise) {
                    spinnerInitialise = true;
                    return;
                }
                String nouveau = STATUTS[position];
                if (!nouveau.equals(task.getStatus())) {
                    changerStatut(nouveau);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        // Bouton Modifier
        btnEdit.setOnClickListener(v -> {
            Intent i = new Intent(TaskDetailsActivity.this, AddTaskActivity.class);
            i.putExtra("task_id", task.getId());     // mode édition
            startActivity(i);
        });

        // Bouton Supprimer
        btnDelete.setOnClickListener(v -> confirmerSuppression());

        btnFocus.setOnClickListener(v -> {
            Intent intent = new Intent(TaskDetailsActivity.this, FocusActivity.class);
            intent.putExtra(FocusActivity.EXTRA_TASK_TITLE, task.getTitle());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recharger après une éventuelle modification
        if (task != null) {
            Task frais = taskPersistant.findById(task.getId(), userId);
            if (frais != null) {
                task = frais;
                afficherTache();
                int pos = indexStatut(task.getStatus());
                if (pos >= 0) {
                    spinnerInitialise = false; // évite un double-update
                    spStatus.setSelection(pos);
                }
            }
        }
    }

    // ---------- Affichage ----------

    private void afficherTache() {
        tvTitle.setText(task.getTitle());
        tvSubject.setText(task.getSubjectName() != null
                ? task.getSubjectName()
                : getString(R.string.no_subject));
        tvDate.setText(task.getDueDate());
        tvDescription.setText(
                task.getDescription() == null || task.getDescription().isEmpty()
                        ? getString(R.string.no_description)
                        : task.getDescription());

        // Priorité
        tvPriority.setText(task.getLocalizedPriority(this));
        tvPriority.setBackgroundColor(couleurPriorite(task.getPriority()));

        // Statut
        tvStatus.setText(task.getLocalizedStatus(this));
        tvStatus.setBackgroundColor(couleurStatut(task.getStatus()));

        // Tâche terminée → barrée
        if (estTerminee(task.getStatus())) {
            tvTitle.setPaintFlags(tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            tvTitle.setAlpha(0.6f);
        } else {
            tvTitle.setPaintFlags(tvTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            tvTitle.setAlpha(1f);
        }
    }

    // ---------- Actions ----------

    private void changerStatut(String nouveauStatut) {
        task.setStatus(nouveauStatut);
        taskPersistant.modifier(task, userId);

        // Rafraîchir l'UI
        tvStatus.setText(nouveauStatut);
        tvStatus.setBackgroundColor(couleurStatut(nouveauStatut));
        afficherTache();

        Toast.makeText(this, R.string.status_updated, Toast.LENGTH_SHORT).show();
    }

    private void confirmerSuppression() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete_title)
                .setMessage(R.string.confirm_delete_msg)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    taskPersistant.supprimer(task.getId(), userId);
                    Toast.makeText(this, R.string.task_deleted, Toast.LENGTH_SHORT).show();
                    finish(); // retour à TasksActivity → onResume recharge
                })
                .show();
    }

    // ---------- Helpers ----------

    private int indexStatut(String status) {
        if (status == null) return -1;
        for (int i = 0; i < STATUTS.length; i++) {
            if (STATUTS[i].equalsIgnoreCase(status.trim())) return i;
        }
        return -1;
    }

    private boolean estTerminee(String status) {
        if (status == null) return false;
        String s = status.trim().toLowerCase();
        return s.equals("terminée") || s.equals("terminee") || s.equals("done");
    }

    private int couleurPriorite(String priority) {
        if (priority == null) return Color.GRAY;
        switch (priority.trim().toLowerCase()) {
            case "élevée":
            case "elevee":
            case "high":    return Color.parseColor("#E53935");   // rouge
            case "moyenne":
            case "medium":  return Color.parseColor("#FB8C00");   // orange
            case "faible":
            case "low":     return Color.parseColor("#43A047");   // vert
            default:        return Color.GRAY;
        }
    }

    private int couleurStatut(String status) {
        if (status == null) return Color.GRAY;
        switch (status.trim().toLowerCase()) {
            case "terminée":
            case "terminee":
            case "done":        return Color.parseColor("#43A047"); // vert
            case "en cours":
            case "in progress": return Color.parseColor("#1E88E5"); // bleu
            default:            return Color.parseColor("#757575"); // gris (À faire)
        }
    }
}
