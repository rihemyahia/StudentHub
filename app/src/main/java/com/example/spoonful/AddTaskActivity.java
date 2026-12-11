
package com.example.spoonful;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddTaskActivity extends AppCompatActivity {

    private EditText etTaskTitle, etTaskDescription;
    private TextView tvDueDate;
    private Spinner spSubject, spPriority;
    private Button btnChooseDate, btnAddTask;

    private TaskPersistant taskPersistant;
    private SubjectsPersistant subjectsPersistant;

    private ArrayList<Subjects> subjectsList;
    private int userId;
    private String dueDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_task);

        etTaskTitle = findViewById(R.id.etTaskTitle);
        etTaskDescription = findViewById(R.id.etTaskDescription);
        tvDueDate = findViewById(R.id.tvDueDate);

        spSubject = findViewById(R.id.spSubject);
        spPriority = findViewById(R.id.spPriority);

        btnChooseDate = findViewById(R.id.btnChooseDate);
        btnAddTask = findViewById(R.id.btnAddTask);

        taskPersistant = new TaskPersistant(this);
        subjectsPersistant = new SubjectsPersistant(this);
        SessionManager sessionManager = new SessionManager(this);

        // Demander la permission de notification (Android 13+)
        NotificationHelper.requestNotificationPermission(this);

        // Récupérer l'utilisateur connecté
        userId = getIntent().getIntExtra("user_id", -1);
if(userId==-1){
    userId=sessionManager.getUserId();
}
        if (userId == -1) {
            Toast.makeText(this,
                    "Utilisateur non identifié",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        chargerSubjects();
        chargerPriorites();

        btnChooseDate.setOnClickListener(v -> choisirDate());
btnAddTask.setOnClickListener(v -> ajouterTask());
    }
    private void ajouterTask() {

        // Récupérer les valeurs saisies
        String title = etTaskTitle.getText().toString().trim();
        String description = etTaskDescription.getText().toString().trim();

        // Vérifier le titre
        if (title.isEmpty()) {
            etTaskTitle.setError(getString(R.string.task_title_hint));
            etTaskTitle.requestFocus();
            return;
        }

        // Vérifier qu'il existe au moins une matière
        if (subjectsList == null || subjectsList.isEmpty()) {
            Toast.makeText(
                    this,
                    getString(R.string.add_subject_first),
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // Vérifier la date limite
        if (dueDate.isEmpty()) {
            Toast.makeText(
                    this,
                    getString(R.string.select_due_date),
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // Récupérer la matière sélectionnée
        int position = spSubject.getSelectedItemPosition();

        if (position < 0 || position >= subjectsList.size()) {
            Toast.makeText(
                    this,
                    getString(R.string.select_subject),
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Subjects selectedSubject = subjectsList.get(position);
        int subjectId = selectedSubject.getId();

        int priorityPosition = spPriority.getSelectedItemPosition();

        String priority;

        switch (priorityPosition) {
            case 0:
                priority = "Faible";
                break;

            case 1:
                priority = "Moyenne";
                break;

            default:
                priority = "Élevée";
                break;
        }

        // Statut initial
        String status = "À faire";

        // Créer la tâche
        Task task = new Task(
                0,
                title,
                description,
                dueDate,
                priority,
                status,
                subjectId,
                userId
        );

        // Enregistrer dans SQLite
        long result = taskPersistant.ajouterTask(task);

        if (result != -1) {
            Toast.makeText(
                    this,
                    getString(R.string.task_added_success),
                    Toast.LENGTH_SHORT
            ).show();

            // 1. Notification immédiate de confirmation
            NotificationHelper.sendTaskReminder(this, title, dueDate);

            // 2. Programmer l'alarme pour le jour J (à 9h00 du matin le jour de la due_date)
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
                Date date = sdf.parse(dueDate);
                if (date != null) {
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime(date);
                    calendar.set(Calendar.HOUR_OF_DAY, 9);
                    calendar.set(Calendar.MINUTE, 0);
                    calendar.set(Calendar.SECOND, 0);

                    long triggerTime = calendar.getTimeInMillis();
                    if (triggerTime > System.currentTimeMillis()) {
                        NotificationHelper.scheduleTaskAlarm(this, title, dueDate, triggerTime);
                    }
                }
            } catch (Exception ignored) {}

            finish();

        } else {
            Toast.makeText(
                    this,
                    getString(R.string.task_add_error),
                    Toast.LENGTH_SHORT
            ).show();
        }
    }   private void chargerSubjects() {

        subjectsList = subjectsPersistant.getAll(userId);

        ArrayList<String> subjectNames = new ArrayList<>();

        for (Subjects s : subjectsList) {
            subjectNames.add(s.getName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                subjectNames
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spSubject.setAdapter(adapter);
    }

    // Charger les priorités traduites
    private void chargerPriorites() {

        String[] priorites = {
                getString(R.string.priority_low),
                getString(R.string.priority_medium),
                getString(R.string.priority_high)
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                priorites
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spPriority.setAdapter(adapter);
    }

    // Afficher le calendrier
    private void choisirDate() {

        Calendar calendar = Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {

                    dueDate = String.format(
                            Locale.ROOT,
                            "%04d-%02d-%02d",
                            selectedYear,
                            selectedMonth + 1,
                            selectedDay
                    );

                    tvDueDate.setText(dueDate);
                },
                year,
                month,
                day
        );

        // Empêcher la sélection d'une date passée
        dialog.getDatePicker().setMinDate(
                calendar.getTimeInMillis()
        );

        dialog.show();
    }
}
